package com.dresshop.api.config;

import com.dresshop.api.model.Categoria;
import com.dresshop.api.model.Producto;
import com.dresshop.api.model.Role;
import com.dresshop.api.model.Usuario;
import com.dresshop.api.repository.CategoriaRepository;
import com.dresshop.api.repository.ProductoRepository;
import com.dresshop.api.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                      UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.saveAll(List.of(
                    new Categoria("Ropa Hombre"),
                    new Categoria("Ropa Mujer"),
                    new Categoria("Calzado"),
                    new Categoria("Accesorios")));
        }

        if (productoRepository.count() == 0) {
            Categoria hombre = categoria("Ropa Hombre");
            Categoria mujer = categoria("Ropa Mujer");
            Categoria calzado = categoria("Calzado");
            Categoria accesorios = categoria("Accesorios");

            productoRepository.saveAll(List.of(
                new Producto("POL-001", "Polera Básica", 12990, 25, 5, hombre, "/img/polerasimple.jpg",
                    "Polera de algodón peinado, corte regular. Una prenda que funciona sola, bajo una chaqueta o bajo un chaleco."),
                new Producto("JEA-001", "Jeans Corte Recto", 29990, 18, 4, mujer, "/img/jeans.jpg",
                    "Mezclilla de peso medio en azul oscuro, corte recto. Más versátil que el skinny y más formal que el cargo."),
                new Producto("CHA-001", "Chaqueta de Mezclilla", 39990, 12, 3, hombre, "/img/chaquetamezclilla.jpg",
                    "Chaqueta clásica de mezclilla con botones metálicos. Abriga lo justo para media estación y combina con casi cualquier color."),
                new Producto("ZAP-001", "Zapatillas Urbanas", 34990, 9, 3, calzado, "/img/zapatillas.jpg",
                    "Zapatillas de lona con suela de goma y detalles en contraste. Pensadas para el día a día en la ciudad."),
                new Producto("BOL-001", "Bolso de Cuero", 24990, 7, 2, accesorios, "/img/bolsocuero.jpg",
                    "Bolso de cuero sintético con correa ajustable y cierre magnético. Capacidad para notebook de 13 pulgadas."),
                new Producto("GOR-001", "Gorro de Lana", 8990, 30, 6, accesorios, "/img/gorrolana.jpg",
                    "Gorro tejido en lana mezclada, talla única. El accesorio que diferencia un atuendo básico de uno con personalidad.")
            ));
        }

        if (usuarioRepository.count() == 0) {
            usuarioRepository.saveAll(List.of(
                new Usuario("11111114", "Admin", "DresShop", "admin@duoc.cl",
                    passwordEncoder.encode("admin123"), "Región Metropolitana", "Santiago",
                    "Antonio Varas 666", Role.ADMIN),
                new Usuario("222222222", "Vendedor", "DresShop", "vendedor@duoc.cl",
                    passwordEncoder.encode("vende123"), "Región Metropolitana", "Santiago",
                    "Antonio Varas 666", Role.VENDEDOR),
                new Usuario("123456785", "Comprador", "Demo", "comprador@gmail.com",
                    passwordEncoder.encode("compra123"), "Región Metropolitana", "Quilicura",
                    "Calle Demo 123", Role.CLIENTE)
            ));
        }
    }

    private Categoria categoria(String nombre) {
        return categoriaRepository.findByNombreIgnoreCase(nombre).orElseThrow();
    }
}