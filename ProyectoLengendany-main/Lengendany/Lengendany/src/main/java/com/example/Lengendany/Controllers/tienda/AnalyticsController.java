package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.User;
import com.example.Lengendany.services.UserService;
import com.example.Lengendany.services.PedidoService;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private UserService userService;

    @Autowired
    private PedidoService pedidoService;

    @GetMapping("/compras")
    public String mostrarAnalytics(Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            return "redirect:/tienda";
        }

        model.addAttribute("usuario", usuario);
        return "analytics/analytics-compras";
    }

    @GetMapping("/api/resumen")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerResumen(Authentication auth) {
        Map<String, Object> response = new HashMap<>();

        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        BigDecimal totalGastado = pedidoService.calcularTotalGastadoGlobal();
        Long totalPedidos = pedidoService.contarPedidosGlobal();
        BigDecimal promedio = pedidoService.calcularPromedioGlobal();

        response.put("success", true);
        response.put("totalGastado", totalGastado.doubleValue());
        response.put("totalPedidos", totalPedidos);
        response.put("promedioPorPedido", promedio.doubleValue());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/compras-por-mes")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerComprasPorMes(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        List<List<Object>> chartData = new ArrayList<>();
        chartData.add(Arrays.asList("Mes", "Total ($)", "Pedidos"));

        List<Object[]> datos = pedidoService.obtenerComprasPorMesGlobal();

        for (Object[] row : datos) {
            Double total = ((BigDecimal) row[1]).doubleValue();
            chartData.add(Arrays.asList(row[0], total, row[2]));
        }

        return ResponseEntity.ok(Map.of("success", true, "data", chartData));
    }

    @GetMapping("/api/productos-mas-comprados")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerProductosMasComprados(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        List<List<Object>> chartData = new ArrayList<>();
        chartData.add(Arrays.asList("Producto", "Cantidad"));

        List<Object[]> datos = pedidoService.obtenerProductosMasCompradosGlobal(10);

        for (Object[] row : datos) {
            chartData.add(Arrays.asList(row[0], row[1]));
        }

        return ResponseEntity.ok(Map.of("success", true, "data", chartData));
    }

    /**
     * API: Productos por categoría
     */
    @GetMapping("/api/productos-por-categoria")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerProductosPorCategoria(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        List<List<Object>> chartData = new ArrayList<>();
        chartData.add(Arrays.asList("Categoría", "Cantidad"));

        List<Object[]> datos = pedidoService.obtenerProductosPorCategoriaGlobal();

        for (Object[] row : datos) {
            chartData.add(Arrays.asList(row[0], row[1]));
        }

        return ResponseEntity.ok(Map.of("success", true, "data", chartData));
    }

    /**
     * API: Ventas por usuario (Top 10)
     */
    @GetMapping("/api/ventas-por-usuario")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerVentasPorUsuario(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        List<List<Object>> chartData = new ArrayList<>();
        chartData.add(Arrays.asList("Usuario", "Total ($)"));

        List<Object[]> datos = pedidoService.obtenerVentasPorUsuarioGlobal(10);

        for (Object[] row : datos) {
            Double total = ((BigDecimal) row[1]).doubleValue();
            chartData.add(Arrays.asList(row[0], total));
        }

        return ResponseEntity.ok(Map.of("success", true, "data", chartData));
    }

    /**
     * API: Proyección de ventas
     */
    @GetMapping("/api/proyeccion-ventas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerProyeccionVentas(
            Authentication auth,
            @RequestParam(defaultValue = "6") int mesesHistorico,
            @RequestParam(defaultValue = "3") int mesesProyeccion) {

        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(Map.of("success", false));

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(Map.of("success", false));

        Map<String, Object> resultado = pedidoService.calcularProyeccionVentasGlobal(
                mesesHistorico,
                mesesProyeccion
        );

        if (!(Boolean) resultado.get("success")) {
            return ResponseEntity.ok(resultado);
        }

        List<List<Object>> chartData = new ArrayList<>();
        chartData.add(Arrays.asList("Mes", "Histórico", "Proyección"));

        @SuppressWarnings("unchecked")
        List<Object[]> proyeccion = (List<Object[]>) resultado.get("proyeccion");

        for (Object[] row : proyeccion) {
            String mes = (String) row[0];
            BigDecimal valor = (BigDecimal) row[1];
            String tipo = (String) row[2];

            if ("Histórico".equals(tipo)) {
                chartData.add(Arrays.asList(mes, valor.doubleValue(), null));
            } else {
                chartData.add(Arrays.asList(mes, null, valor.doubleValue()));
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", chartData,
                "promedioMensual", resultado.get("promedioMensual"),
                "tendencia", resultado.get("tendencia")
        ));
    }

    /**
     * EXPORTAR A EXCEL - Incluye las 5 gráficas
     */
    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(null);

        User usuario = userService.findByEmail(auth.getName());
        if (usuario == null || !"ADMIN".equals(usuario.getRol()))
            return ResponseEntity.status(403).body(null);

        try {
            XSSFWorkbook workbook = new XSSFWorkbook();

            // HOJA 1: RESUMEN
            Sheet resumenSheet = workbook.createSheet("Resumen");
            Row r1 = resumenSheet.createRow(0);
            r1.createCell(0).setCellValue("Total Gastado");
            r1.createCell(1).setCellValue(pedidoService.calcularTotalGastadoGlobal().doubleValue());

            Row r2 = resumenSheet.createRow(1);
            r2.createCell(0).setCellValue("Total Pedidos");
            r2.createCell(1).setCellValue(pedidoService.contarPedidosGlobal());

            Row r3 = resumenSheet.createRow(2);
            r3.createCell(0).setCellValue("Promedio por Pedido");
            r3.createCell(1).setCellValue(pedidoService.calcularPromedioGlobal().doubleValue());

            // HOJA 2: COMPRAS POR MES
            Sheet mesSheet = workbook.createSheet("Compras por Mes");
            Row header1 = mesSheet.createRow(0);
            header1.createCell(0).setCellValue("Mes");
            header1.createCell(1).setCellValue("Total ($)");
            header1.createCell(2).setCellValue("Pedidos");

            List<Object[]> comprasMes = pedidoService.obtenerComprasPorMesGlobal();
            int rowIndex = 1;
            for (Object[] row : comprasMes) {
                Row excelRow = mesSheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(row[0].toString());
                excelRow.createCell(1).setCellValue(((BigDecimal) row[1]).doubleValue());
                excelRow.createCell(2).setCellValue(((Number) row[2]).intValue());
            }

            // HOJA 3: PRODUCTOS MÁS COMPRADOS
            Sheet prodSheet = workbook.createSheet("Top Productos");
            Row header2 = prodSheet.createRow(0);
            header2.createCell(0).setCellValue("Producto");
            header2.createCell(1).setCellValue("Cantidad");

            List<Object[]> productos = pedidoService.obtenerProductosMasCompradosGlobal(10);
            rowIndex = 1;
            for (Object[] row : productos) {
                Row excelRow = prodSheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(row[0].toString());
                excelRow.createCell(1).setCellValue(((Number) row[1]).intValue());
            }

            // HOJA 4: PRODUCTOS POR CATEGORÍA
            Sheet catSheet = workbook.createSheet("Productos por Categoria");
            Row header3 = catSheet.createRow(0);
            header3.createCell(0).setCellValue("Categoría");
            header3.createCell(1).setCellValue("Cantidad");

            List<Object[]> categorias = pedidoService.obtenerProductosPorCategoriaGlobal();
            rowIndex = 1;
            for (Object[] row : categorias) {
                Row excelRow = catSheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(row[0].toString());
                excelRow.createCell(1).setCellValue(((Number) row[1]).intValue());
            }

            // HOJA 5: VENTAS POR USUARIO
            Sheet userSheet = workbook.createSheet("Ventas por Usuario");
            Row header4 = userSheet.createRow(0);
            header4.createCell(0).setCellValue("Usuario");
            header4.createCell(1).setCellValue("Total ($)");

            List<Object[]> usuarios = pedidoService.obtenerVentasPorUsuarioGlobal(20);
            rowIndex = 1;
            for (Object[] row : usuarios) {
                Row excelRow = userSheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(row[0].toString());
                excelRow.createCell(1).setCellValue(((BigDecimal) row[1]).doubleValue());
            }

            // HOJA 6: PROYECCIÓN DE VENTAS
            Sheet proySheet = workbook.createSheet("Proyeccion Ventas");
            Map<String, Object> proyeccion = pedidoService.calcularProyeccionVentasGlobal(6, 3);

            if ((Boolean) proyeccion.get("success")) {
                Row header5 = proySheet.createRow(0);
                header5.createCell(0).setCellValue("Mes");
                header5.createCell(1).setCellValue("Monto ($)");
                header5.createCell(2).setCellValue("Tipo");

                @SuppressWarnings("unchecked")
                List<Object[]> datosProyeccion = (List<Object[]>) proyeccion.get("proyeccion");
                rowIndex = 1;
                for (Object[] row : datosProyeccion) {
                    Row excelRow = proySheet.createRow(rowIndex++);
                    excelRow.createCell(0).setCellValue(row[0].toString());
                    excelRow.createCell(1).setCellValue(((BigDecimal) row[1]).doubleValue());
                    excelRow.createCell(2).setCellValue(row[2].toString());
                }

                // Agregar información de resumen
                Row infoRow1 = proySheet.createRow(rowIndex + 2);
                infoRow1.createCell(0).setCellValue("Promedio Mensual:");
                infoRow1.createCell(1).setCellValue(((BigDecimal) proyeccion.get("promedioMensual")).doubleValue());

                Row infoRow2 = proySheet.createRow(rowIndex + 3);
                infoRow2.createCell(0).setCellValue("Tendencia (%):");
                infoRow2.createCell(1).setCellValue(((BigDecimal) proyeccion.get("tendencia")).doubleValue());
            }

            // Auto-ajustar columnas
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                for (int j = 0; j < 3; j++) {
                    sheet.autoSizeColumn(j);
                }
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            workbook.close();

            byte[] excelBytes = bos.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", "analytics_legendany_completo.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}