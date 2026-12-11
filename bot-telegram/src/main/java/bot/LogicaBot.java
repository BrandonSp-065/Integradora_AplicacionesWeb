package bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("/start")) {
                return menu();
            }

            if (minusculas.equals("listar")) {
                return listar();
            }

            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }

            if (minusculas.equals("categorias")) {
                return categorias();
            }

            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }

            return "No entendi. Escribe menu para ver lo que puedo hacer.";

        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    // MENU DEL BOT

    private String menu() {
        return "Bienvenido a La Tiendita de Brandon\n\n"
                + "Comandos disponibles:\n"
                + "- listar: ver todos los productos\n"
                + "- buscar 1: buscar un producto por ID\n"
                + "- categorias: ver las categorias\n"
                + "- agregar Nombre, stock, precio, categoriaId\n\n"
                + "Ejemplo:\n"
                + "agregar Mouse, 10, 500, 1";
    }

    // LISTAR PRODUCTOS

    private String listar() throws Exception {

        String json = api.get("/api/products");

        if (json == null) {
            return "No se encontro la ruta de productos.";
        }

        JSONArray elementos = new JSONArray(json);

        if (elementos.length() == 0) {
            return "No hay productos registrados.";
        }

        StringBuilder sb = new StringBuilder("Productos disponibles:\n\n");

        for (int i = 0; i < elementos.length(); i++) {

            JSONObject e = elementos.getJSONObject(i);

            sb.append(e.getLong("id")).append(". ")
                    .append(e.getString("name")).append("\n");

            sb.append("Precio: $")
                    .append(e.getDouble("price")).append("\n");

            if (!e.isNull("porcentaje")) {
                sb.append("Descuento: ")
                        .append(e.getDouble("porcentaje")).append("%\n");
            }

            if (!e.isNull("precioFinal")) {
                sb.append("Precio final: $")
                        .append(e.getDouble("precioFinal")).append("\n");
            } else {
                sb.append("Descuento no disponible\n");
            }

            sb.append("Stock: ")
                    .append(e.getInt("stock")).append("\n");

            sb.append("Categoria: ")
                    .append(e.getString("categoryName")).append("\n\n");
        }

        return sb.toString();
    }

    // BUSCAR PRODUCTO POR ID

    private String buscar(String texto) throws Exception {

        String[] partes = texto.split("\\s+");

        if (partes.length != 2) {
            return "Formato correcto: buscar 1";
        }

        long id;

        try {
            id = Long.parseLong(partes[1]);

            if (id <= 0) {
                return "El ID debe ser mayor que cero.";
            }

        } catch (NumberFormatException e) {
            return "El ID debe ser un numero.";
        }

        String json = api.get("/api/products/" + id);

        if (json == null) {
            return "No se encontro el producto con ID " + id;
        }

        JSONObject producto = new JSONObject(json);

        StringBuilder sb = new StringBuilder("Producto encontrado:\n\n");

        sb.append("ID: ").append(producto.getLong("id")).append("\n");

        sb.append("Nombre: ")
                .append(producto.getString("name")).append("\n");

        sb.append("Precio: $")
                .append(producto.getDouble("price")).append("\n");

        sb.append("Stock: ")
                .append(producto.getInt("stock")).append("\n");

        sb.append("Categoria: ")
                .append(producto.getString("categoryName")).append("\n");

        if (!producto.isNull("porcentaje")) {
            sb.append("Descuento: ")
                    .append(producto.getDouble("porcentaje")).append("%\n");
        }

        if (!producto.isNull("precioFinal")) {
            sb.append("Precio final: $")
                    .append(producto.getDouble("precioFinal"));
        } else {
            sb.append("Descuento no disponible");
        }

        return sb.toString();
    }

    // LISTAR CATEGORIAS

    private String categorias() throws Exception {

        String json = api.get("/api/categories");

        if (json == null) {
            return "No se encontro la ruta de categorias.";
        }

        JSONArray elementos = new JSONArray(json);

        if (elementos.length() == 0) {
            return "No hay categorias registradas.";
        }

        StringBuilder sb = new StringBuilder("Categorias disponibles:\n\n");

        for (int i = 0; i < elementos.length(); i++) {

            JSONObject e = elementos.getJSONObject(i);

            sb.append(e.getLong("id")).append(". ")
                    .append(e.getString("name")).append("\n");
        }

        return sb.toString();
    }

    // AGREGAR PRODUCTO

    private String agregar(String texto) throws Exception {

        String datos = texto.substring("agregar".length()).trim();

        String[] partes = datos.split(",", -1);

        if (partes.length != 4) {
            return "Formato correcto:\n"
                    + "agregar Nombre, stock, precio, categoriaId\n\n"
                    + "Ejemplo: agregar Mouse, 10, 500, 1";
        }

        String nombre = partes[0].trim();

        int stock;
        double precio;
        long categoriaId;

        try {
            stock = Integer.parseInt(partes[1].trim());
            precio = Double.parseDouble(partes[2].trim());
            categoriaId = Long.parseLong(partes[3].trim());

        } catch (NumberFormatException e) {
            return "El stock, precio e ID de categoria deben ser numeros.";
        }

        if (nombre.isEmpty() || stock < 0 || !Double.isFinite(precio)
                || precio <= 0 || categoriaId <= 0) {

            return "Datos incorrectos. Revisa los valores ingresados.";
        }

        JSONObject json = new JSONObject();

        json.put("name", nombre);
        json.put("stock", stock);
        json.put("price", precio);
        json.put("categoryId", categoriaId);

        int codigo = api.post("/api/products", json.toString());

        if (codigo == 201) {
            return "Producto registrado correctamente.\n\n"
                    + "Nombre: " + nombre + "\n"
                    + "Stock: " + stock + "\n"
                    + "Precio: $" + precio + "\n"
                    + "ID de categoria: " + categoriaId;
        }

        if (codigo == 401) {
            return "Credenciales incorrectas. Revisa credenciales.txt.";
        }

        if (codigo == 400) {
            return "Datos incorrectos o incompletos.";
        }

        if (codigo == 404) {
            return "No se encontro la categoria indicada o la ruta solicitada.";
        }

        return "No se pudo registrar el producto. Codigo: " + codigo;
    }
}