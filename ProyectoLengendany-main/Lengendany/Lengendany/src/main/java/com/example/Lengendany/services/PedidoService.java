package com.example.Lengendany.services;

import com.example.Lengendany.models.Pedido;
import com.example.Lengendany.models.PedidoDetalle;
import com.example.Lengendany.models.Producto;
import com.example.Lengendany.repository.PedidoDetalleRepository;
import com.example.Lengendany.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PedidoDetalleRepository pedidoDetalleRepository;

    /**
     * Guardar un nuevo pedido
     */
    @Transactional
    public Pedido guardarPedido(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }

    // ═══════════════════════════════════════════════════════════
    // ⭐⭐⭐ MÉTODO CORREGIDO: FILTRO DE DIRECCIONES DUPLICADAS ⭐⭐⭐
    // ═══════════════════════════════════════════════════════════
    public List<Pedido> obtenerDireccionesPorUsuarioId(Long usuarioId) {
        // 1. Traemos todo el historial de la base de datos
        List<Pedido> historialCompleto = pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);

        System.out.println("--- 🔍 INICIANDO FILTRO DE DIRECCIONES PARA USUARIO " + usuarioId + " ---");
        System.out.println("Total de pedidos en historial: " + historialCompleto.size());

        List<Pedido> direccionesUnicas = new ArrayList<>();
        Set<String> firmasVistas = new HashSet<>();

        for (Pedido p : historialCompleto) {
            // Aseguramos que no haya nulos
            String calle = p.getDireccionCalle() != null ? p.getDireccionCalle() : "";
            String num = p.getDireccionNumExt() != null ? p.getDireccionNumExt() : "";
            String cp = p.getDireccionCp() != null ? p.getDireccionCp() : ""; // Ojo: getDireccionCp (minúscula)
            String col = p.getDireccionColonia() != null ? p.getDireccionColonia() : "";
            String ciudad = p.getDireccionCiudad() != null ? p.getDireccionCiudad() : "";

            // CREAMOS LA FIRMA ÚNICA
            // Concatenamos todo, convertimos a minúsculas y quitamos TODOS los espacios
            String firma = (calle + "|" + num + "|" + cp + "|" + col + "|" + ciudad)
                    .toLowerCase()
                    .replace(" ", "")
                    .trim();

            if (!firmasVistas.contains(firma)) {
                direccionesUnicas.add(p);
                firmasVistas.add(firma);
                System.out.println("   ✅ AGREGADA: " + firma);
            } else {
                System.out.println("   ❌ DUPLICADA (IGNORADA): " + firma);
            }
        }

        System.out.println("Total direcciones visuales: " + direccionesUnicas.size());
        System.out.println("-----------------------------------------------------");

        return direccionesUnicas;
    }
    // ═══════════════════════════════════════════════════════════

    public List<Pedido> obtenerDirecciones(Long usuarioId) {
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    public Pedido obtenerPedidoPorId(Long id) {
        Optional<Pedido> pedido = pedidoRepository.findById(id);
        return pedido.orElse(null);
    }

    /**
     * Obtener pedidos de un usuario (Historial completo sin filtrar)
     */
    public List<Pedido> obtenerPedidosPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);
    }

    /**
     * Obtener pedido por número
     */
    public Pedido obtenerPedidoPorNumero(String numeroPedido) {
        Optional<Pedido> pedido = pedidoRepository.findByNumeroPedido(numeroPedido);
        return pedido.orElse(null);
    }

    /**
     * Obtener pedidos por estado
     */
    public List<Pedido> obtenerPedidosPorEstado(String estado) {
        return pedidoRepository.findByEstado(estado);
    }

    /**
     * Actualizar estado del pedido
     */
    @Transactional
    public Pedido actualizarEstado(Long pedidoId, String nuevoEstado) {
        Optional<Pedido> pedidoOpt = pedidoRepository.findById(pedidoId);
        if (pedidoOpt.isPresent()) {
            Pedido pedido = pedidoOpt.get();
            pedido.setEstado(nuevoEstado);
            return pedidoRepository.save(pedido);
        }
        return null;
    }

    /**
     * Guardar detalle de pedido
     */
    @Transactional
    public PedidoDetalle guardarDetalle(PedidoDetalle detalle) {
        return pedidoDetalleRepository.save(detalle);
    }

    /**
     * Obtener detalles de un pedido
     */
    public List<PedidoDetalle> obtenerDetallesPorPedido(Long pedidoId) {
        return pedidoDetalleRepository.findByPedidoId(pedidoId);
    }

    /**
     * Obtener todos los pedidos
     */
    public List<Pedido> obtenerTodosPedidos() {
        return pedidoRepository.findAll();
    }

    /**
     * Eliminar pedido
     */
    @Transactional
    public void eliminarPedido(Long pedidoId) {
        pedidoRepository.deleteById(pedidoId);
    }

    // ═══════════════════════════════════════════════════════════
    //  MÉTRICAS POR USUARIO
    // ═══════════════════════════════════════════════════════════

    public BigDecimal calcularTotalGastado(Long usuarioId) {
        List<Pedido> pedidos = pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);
        return pedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long contarPedidos(Long usuarioId) {
        return (long) pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId).size();
    }

    public BigDecimal calcularPromedioPorPedido(Long usuarioId) {
        List<Pedido> pedidos = pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);
        if (pedidos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = pedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(pedidos.size()), 2, RoundingMode.HALF_UP);
    }

    public List<Object[]> obtenerComprasPorMes(Long usuarioId) {
        List<Pedido> pedidos = pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);

        Map<String, List<Pedido>> pedidosPorMes = pedidos.stream()
                .collect(Collectors.groupingBy(p -> {
                    return p.getFechaPedido().format(DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "ES")));
                }));

        List<Object[]> resultado = new ArrayList<>();
        pedidosPorMes.forEach((mes, listaPedidos) -> {
            BigDecimal totalMes = listaPedidos.stream()
                    .map(Pedido::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            resultado.add(new Object[]{mes, totalMes, listaPedidos.size()});
        });

        return resultado;
    }

    public List<Object[]> obtenerProductosMasComprados(Long usuarioId, int limite) {
        List<Pedido> pedidos = pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);

        Map<String, Long> productosContador = new HashMap<>();

        for (Pedido pedido : pedidos) {
            List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoId(pedido.getId());
            for (PedidoDetalle detalle : detalles) {
                String nombreProducto = detalle.getProducto().getNombre();
                productosContador.put(
                        nombreProducto,
                        productosContador.getOrDefault(nombreProducto, 0L) + detalle.getCantidad()
                );
            }
        }

        return productosContador.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // MÉTRICAS GLOBALES PARA ADMIN
    // ═══════════════════════════════════════════════════════════

    public BigDecimal calcularTotalGastadoGlobal() {
        List<Pedido> todosPedidos = pedidoRepository.findAll();
        return todosPedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long contarPedidosGlobal() {
        return pedidoRepository.count();
    }

    public BigDecimal calcularPromedioGlobal() {
        List<Pedido> todosPedidos = pedidoRepository.findAll();
        if (todosPedidos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = todosPedidos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(todosPedidos.size()), 2, RoundingMode.HALF_UP);
    }

    public List<Object[]> obtenerComprasPorMesGlobal() {
        List<Pedido> todosPedidos = pedidoRepository.findAll();

        Map<String, List<Pedido>> pedidosPorMes = todosPedidos.stream()
                .collect(Collectors.groupingBy(p -> {
                    return p.getFechaPedido().format(DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "ES")));
                }));

        List<Object[]> resultado = new ArrayList<>();
        pedidosPorMes.forEach((mes, listaPedidos) -> {
            BigDecimal totalMes = listaPedidos.stream()
                    .map(Pedido::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            resultado.add(new Object[]{mes, totalMes, listaPedidos.size()});
        });

        return resultado;
    }

    public List<Object[]> obtenerProductosMasCompradosGlobal(int limite) {
        List<Pedido> todosPedidos = pedidoRepository.findAll();

        Map<String, Long> productosContador = new HashMap<>();

        for (Pedido pedido : todosPedidos) {
            List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoId(pedido.getId());
            for (PedidoDetalle detalle : detalles) {
                String nombreProducto = detalle.getProducto().getNombre();
                productosContador.put(
                        nombreProducto,
                        productosContador.getOrDefault(nombreProducto, 0L) + detalle.getCantidad()
                );
            }
        }

        return productosContador.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .collect(Collectors.toList());
    }

    public List<Object[]> obtenerProductosPorCategoriaGlobal() {
        List<Pedido> todosPedidos = pedidoRepository.findAll();

        Map<String, Long> categoriaContador = new HashMap<>();

        for (Pedido pedido : todosPedidos) {
            List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoId(pedido.getId());

            for (PedidoDetalle detalle : detalles) {
                String categoria = extraerCategoria(detalle.getProducto());
                categoriaContador.put(
                        categoria,
                        categoriaContador.getOrDefault(categoria, 0L) + detalle.getCantidad()
                );
            }
        }

        return categoriaContador.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .collect(Collectors.toList());
    }

    private String extraerCategoria(Producto producto) {
        if (producto == null || producto.getNombre() == null) {
            return "Sin Categoría";
        }

        String nombre = producto.getNombre().toLowerCase();
        String sku = producto.getSku() != null ? producto.getSku().toUpperCase() : "";

        if (nombre.contains("playera") || nombre.contains("camisa") || nombre.contains("polo")) {
            return "Playeras";
        } else if (nombre.contains("sudadera") || nombre.contains("hoodie")) {
            return "Sudaderas";
        } else if (nombre.contains("pantalón") || nombre.contains("pants") || nombre.contains("short")) {
            return "Pantalones";
        } else if (nombre.contains("gorra") || nombre.contains("sombrero") || nombre.contains("cap")) {
            return "Accesorios";
        } else if (nombre.contains("zapato") || nombre.contains("tenis") || nombre.contains("calzado")) {
            return "Calzado";
        } else if (sku.startsWith("ACC")) {
            return "Accesorios";
        } else if (sku.startsWith("TOP")) {
            return "Playeras";
        } else if (sku.startsWith("BOT")) {
            return "Pantalones";
        } else {
            return "Otros";
        }
    }

    public List<Object[]> obtenerVentasPorUsuarioGlobal(int limite) {
        List<Pedido> todosPedidos = pedidoRepository.findAll();

        Map<Long, BigDecimal> ventasPorUsuario = new HashMap<>();
        Map<Long, String> nombreUsuarios = new HashMap<>();

        for (Pedido pedido : todosPedidos) {
            Long usuarioId = pedido.getUsuarioId();
            BigDecimal total = pedido.getTotal();

            ventasPorUsuario.put(
                    usuarioId,
                    ventasPorUsuario.getOrDefault(usuarioId, BigDecimal.ZERO).add(total)
            );

            if (!nombreUsuarios.containsKey(usuarioId)) {
                nombreUsuarios.put(usuarioId, pedido.getDireccionNombre());
            }
        }

        return ventasPorUsuario.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .limit(limite)
                .map(e -> new Object[]{
                        nombreUsuarios.getOrDefault(e.getKey(), "Usuario #" + e.getKey()),
                        e.getValue()
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> calcularProyeccionVentasGlobal(int mesesHistorico, int mesesProyeccion) {
        List<Pedido> todosPedidos = pedidoRepository.findAll();

        if (todosPedidos.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "No hay datos históricos",
                    "proyeccion", Collections.emptyList()
            );
        }

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fechaInicio = ahora.minusMonths(mesesHistorico);

        List<Pedido> pedidosRecientes = todosPedidos.stream()
                .filter(p -> p.getFechaPedido().isAfter(fechaInicio))
                .collect(Collectors.toList());

        if (pedidosRecientes.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "No hay datos recientes suficientes",
                    "proyeccion", Collections.emptyList()
            );
        }

        Map<String, BigDecimal> ventasPorMes = pedidosRecientes.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getFechaPedido().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.mapping(
                                Pedido::getTotal,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        BigDecimal promedioMensual = ventasPorMes.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(ventasPorMes.size()), 2, RoundingMode.HALF_UP);

        List<BigDecimal> valores = new ArrayList<>(ventasPorMes.values());
        BigDecimal tendencia = BigDecimal.ZERO;

        if (valores.size() >= 2) {
            BigDecimal ultimosMeses = valores.subList(Math.max(0, valores.size() - 3), valores.size())
                    .stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(Math.min(3, valores.size())), 2, RoundingMode.HALF_UP);

            BigDecimal primerosMeses = valores.subList(0, Math.min(3, valores.size()))
                    .stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(Math.min(3, valores.size())), 2, RoundingMode.HALF_UP);

            if (primerosMeses.compareTo(BigDecimal.ZERO) > 0) {
                tendencia = ultimosMeses.subtract(primerosMeses)
                        .divide(primerosMeses, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
            }
        }

        List<Object[]> proyeccion = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "ES"));

        for (int i = mesesHistorico - 1; i >= 0; i--) {
            LocalDateTime mes = ahora.minusMonths(i);
            String mesFormato = mes.format(formatter);
            String mesClave = mes.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            BigDecimal valor = ventasPorMes.getOrDefault(mesClave, BigDecimal.ZERO);
            proyeccion.add(new Object[]{mesFormato, valor, "Histórico"});
        }

        BigDecimal factorCrecimiento = BigDecimal.ONE.add(
                tendencia.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)
        );

        BigDecimal valorProyectado = promedioMensual;
        for (int i = 1; i <= mesesProyeccion; i++) {
            LocalDateTime mes = ahora.plusMonths(i);
            String mesFormato = mes.format(formatter);

            valorProyectado = valorProyectado.multiply(factorCrecimiento)
                    .setScale(2, RoundingMode.HALF_UP);

            proyeccion.add(new Object[]{mesFormato, valorProyectado, "Proyección"});
        }

        return Map.of(
                "success", true,
                "promedioMensual", promedioMensual,
                "tendencia", tendencia,
                "proyeccion", proyeccion
        );
    }
}