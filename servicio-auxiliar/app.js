// ============================================================
//  SERVICIO AUXILIAR: ARRANQUE (Express)
//
//  Este servicio tiene UNA sola responsabilidad: una regla o
//  un calculo de tu dominio. NO tiene base de datos y NO habla
//  con el bot: solo le contesta a tu API principal.
//
//  Ejemplos de responsabilidad segun tu dominio:
//    - Tienda:     descuentos por categoria
//    - Biblioteca: multa por dias de atraso
//    - Cafeteria:  costo de envio por zona
//    - Gimnasio:   calorias estimadas por rutina
//
//  El endpoint de ejemplo ya funciona. Tu trabajo es cambiar
//  la regla de adentro por la de TU dominio.
// ============================================================


const express = require("express");
const app = express();

const PORT = process.env.PORT || 3001;

app.use(express.json());

// Ruta de salud.
app.get("/", (req, res) => {
    res.json({ servicio: "auxiliar", estado: "ok" });
});

// Descuentos por categoria.
const DESCUENTOS = {
    "Electronica": 18,
    "Hogar": 7,
    "Deportes": 23,
    "Juguetes": 16,
    "Calzado": 9
};

app.get("/api/descuento", (req, res) => {

    const precio = parseFloat(req.query.precio);
    const categoria = req.query.categoria || "";

    if (isNaN(precio)) {
        return res.status(400).json({
            message: "El precio es requerido y debe ser numerico"
        });
    }

    const porcentaje = DESCUENTOS[categoria] || 0;

    const precioFinal =
        Math.round(precio * (1 - porcentaje / 100) * 100) / 100;

    res.json({
        precio: precio,
        categoria: categoria,
        porcentaje: porcentaje,
        precioFinal: precioFinal
    });
});

app.listen(PORT, () => {
    console.log("Servicio auxiliar corriendo en el puerto " + PORT);
});
