package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Pedido;
import com.example.Lengendany.models.PedidoDetalle;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.PedidoService;
import com.example.Lengendany.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/pedido")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private UserService userService;

    /**
     *  Mostrar lista de pedidos del usuario CON DETALLES
     */
    @GetMapping("/mis-pedidos")
    public String misPedidos(Model model, Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" MOSTRANDO MIS PEDIDOS");
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                System.err.println(" Usuario no autenticado");
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                System.err.println(" Usuario no encontrado");
                return "redirect:/login";
            }

            System.out.println(" Usuario: " + usuario.getEmail() + " (ID: " + usuario.getId() + ")");

            List<Pedido> pedidos = pedidoService.obtenerPedidosPorUsuario(usuario.getId());
            System.out.println(" Total de pedidos encontrados: " + (pedidos != null ? pedidos.size() : 0));

            //  CARGAR LOS DETALLES DE CADA PEDIDO
            if (pedidos != null && !pedidos.isEmpty()) {
                for (Pedido pedido : pedidos) {
                    List<PedidoDetalle> detalles = pedidoService.obtenerDetallesPorPedido(pedido.getId());
                    pedido.setDetalles(detalles);
                    System.out.println(" Pedido " + pedido.getNumeroPedido() + " tiene " +
                            (detalles != null ? detalles.size() : 0) + " productos");
                }
            }

            model.addAttribute("pedidos", pedidos);
            model.addAttribute("usuario", usuario);

            System.out.println(" Renderizando: tienda/mis-pedidos");
            System.out.println("═══════════════════════════════════════════");

            return "tienda/mis-pedidos";

        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println(" ERROR AL CARGAR MIS PEDIDOS");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");

            model.addAttribute("error", true);
            model.addAttribute("mensaje", "Error al cargar los pedidos");
            return "tienda/mis-pedidos";
        }
    }

    /**
     * Ver detalle de un pedido específico
     */
    @GetMapping("/detalle/{id}")
    public String detallePedido(@PathVariable Long id, Model model, Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" MOSTRANDO DETALLE DEL PEDIDO #" + id);
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                System.err.println(" Usuario no autenticado");
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                System.err.println(" Usuario no encontrado");
                return "redirect:/login";
            }

            Pedido pedido = pedidoService.obtenerPedidoPorId(id);

            if (pedido == null) {
                System.err.println(" Pedido no encontrado");
                return "redirect:/pedido/mis-pedidos?error=not_found";
            }

            // Verificar que el pedido pertenece al usuario
            if (!pedido.getUsuarioId().equals(usuario.getId())) {
                System.err.println(" Acceso denegado - Pedido no pertenece al usuario");
                return "redirect:/pedido/mis-pedidos?error=access_denied";
            }

            List<PedidoDetalle> detalles = pedidoService.obtenerDetallesPorPedido(id);

            model.addAttribute("pedido", pedido);
            model.addAttribute("detalles", detalles);

            System.out.println(" Pedido encontrado: " + pedido.getNumeroPedido());
            System.out.println(" Total de productos: " + (detalles != null ? detalles.size() : 0));
            System.out.println("═══════════════════════════════════════════");

            return "tienda/detalle-pedido";

        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println(" ERROR AL CARGAR DETALLE");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");

            return "redirect:/pedido/mis-pedidos?error=load_error";
        }
    }

    /**
     *  Exportar todos los pedidos a Excel
     */
    @GetMapping("/exportar/excel")
    public void exportarPedidosExcel(Authentication auth, HttpServletResponse response) throws IOException {
        System.out.println(" EXPORTANDO PEDIDOS A EXCEL");

        try {
            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            List<Pedido> pedidos = pedidoService.obtenerPedidosPorUsuario(usuario.getId());

            // Crear workbook
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Mis Pedidos");

            // Estilo para header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);

            // Estilo para datos
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {"N° Pedido", "Fecha", "Estado", "Método Pago", "Total", "Ciudad", "Teléfono"};

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Datos
            int rowNum = 1;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Pedido pedido : pedidos) {
                Row row = sheet.createRow(rowNum++);

                Cell cell0 = row.createCell(0);
                cell0.setCellValue(pedido.getNumeroPedido());
                cell0.setCellStyle(dataStyle);

                Cell cell1 = row.createCell(1);
                cell1.setCellValue(pedido.getFechaPedido().format(formatter));
                cell1.setCellStyle(dataStyle);

                Cell cell2 = row.createCell(2);
                cell2.setCellValue(pedido.getEstado());
                cell2.setCellStyle(dataStyle);

                Cell cell3 = row.createCell(3);
                cell3.setCellValue(pedido.getMetodoPago());
                cell3.setCellStyle(dataStyle);

                Cell cell4 = row.createCell(4);
                cell4.setCellValue("$" + pedido.getTotal().doubleValue());
                cell4.setCellStyle(dataStyle);

                Cell cell5 = row.createCell(5);
                cell5.setCellValue(pedido.getDireccionCiudad() + ", " + pedido.getDireccionEstado());
                cell5.setCellStyle(dataStyle);

                Cell cell6 = row.createCell(6);
                cell6.setCellValue(pedido.getDireccionTelefono());
                cell6.setCellStyle(dataStyle);
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Configurar response
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=mis-pedidos-" + usuario.getEmail() + ".xlsx");

            // Escribir el archivo
            workbook.write(response.getOutputStream());
            workbook.close();

            System.out.println(" Excel generado exitosamente");

        } catch (Exception e) {
            System.err.println(" Error al generar Excel: " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar Excel");
        }
    }

    /**
     * Exportar un pedido específico a Excel
     */
    @GetMapping("/exportar/excel/{id}")
    public void exportarPedidoExcel(@PathVariable Long id, Authentication auth, HttpServletResponse response) throws IOException {
        System.out.println(" EXPORTANDO PEDIDO #" + id + " A EXCEL");

        try {
            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            Pedido pedido = pedidoService.obtenerPedidoPorId(id);
            if (pedido == null || !pedido.getUsuarioId().equals(usuario.getId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            List<PedidoDetalle> detalles = pedidoService.obtenerDetallesPorPedido(id);

            // Crear workbook
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Pedido " + pedido.getNumeroPedido());

            // Estilos
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Título
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("PEDIDO: " + pedido.getNumeroPedido());
            titleCell.setCellStyle(titleStyle);

            // Información del pedido
            int rowNum = 2;
            sheet.createRow(rowNum++).createCell(0).setCellValue("Fecha: " + pedido.getFechaPedido().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            sheet.createRow(rowNum++).createCell(0).setCellValue("Estado: " + pedido.getEstado());
            sheet.createRow(rowNum++).createCell(0).setCellValue("Método de Pago: " + pedido.getMetodoPago());
            sheet.createRow(rowNum++).createCell(0).setCellValue("Dirección: " + pedido.getDireccionCalle() + ", " + pedido.getDireccionCiudad());

            rowNum += 2; // Espacio

            // Header de productos
            Row headerRow = sheet.createRow(rowNum++);
            String[] columns = {"Producto", "Cantidad", "Precio Unitario", "Subtotal"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Productos
            for (PedidoDetalle detalle : detalles) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(detalle.getProducto() != null ? detalle.getProducto().getNombre() : "Producto");
                row.createCell(1).setCellValue(detalle.getCantidad());
                row.createCell(2).setCellValue("$" + detalle.getPrecioUnitario().doubleValue());
                row.createCell(3).setCellValue("$" + detalle.getSubtotal().doubleValue());
            }

            rowNum += 1; // Espacio

            // Total
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabelCell = totalRow.createCell(2);
            totalLabelCell.setCellValue("TOTAL:");
            totalLabelCell.setCellStyle(headerStyle);

            Cell totalValueCell = totalRow.createCell(3);
            totalValueCell.setCellValue("$" + pedido.getTotal().doubleValue());
            CellStyle totalStyle = workbook.createCellStyle();
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalFont.setColor(IndexedColors.GREEN.getIndex());
            totalStyle.setFont(totalFont);
            totalValueCell.setCellStyle(totalStyle);

            // Ajustar columnas
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            // Configurar response
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=pedido-" + pedido.getNumeroPedido() + ".xlsx");

            workbook.write(response.getOutputStream());
            workbook.close();

            System.out.println(" Excel del pedido generado exitosamente");

        } catch (Exception e) {
            System.err.println(" Error al generar Excel: " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}