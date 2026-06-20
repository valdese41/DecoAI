package com.example.decoai.model

data class DecorationStyle(
    val id: String,
    val name: String,
    val description: String,
    val promptDescription: String
)

val decorationStyles = listOf(
    DecorationStyle(
        "minimalista",
        "Minimalista",
        "Menos es más. Espacios despejados y funcionales.",
        "un estilo minimalista con pocos muebles, líneas limpias y mucho espacio abierto."
    ),
    DecorationStyle(
        "moderna",
        "Moderna",
        "Líneas rectas, materiales industriales y elegancia.",
        "un estilo moderno con materiales como vidrio y metal, y un diseño sofisticado."
    ),
    DecorationStyle(
        "vintage",
        "Vintage",
        "Encanto retro con muebles clásicos y nostálgicos.",
        "un estilo vintage con muebles antiguos restaurados, patrones clásicos y colores cálidos."
    ),
    DecorationStyle(
        "tradicional",
        "Tradicional",
        "Comodidad clásica, simetría y detalles detallados.",
        "un estilo tradicional con muebles robustos, maderas oscuras y una sensación acogedora."
    ),
    DecorationStyle(
        "industrial",
        "Industrial",
        "Paredes de ladrillo, metal expuesto y aire urbano.",
        "un estilo industrial con texturas crudas, elementos metálicos y un ambiente de loft urbano."
    ),
    DecorationStyle(
        "escandinava",
        "Escandinava",
        "Luz natural, sencillez y calidez nórdica.",
        "un estilo escandinavo con mucha luz natural, maderas claras y textiles acogedores."
    )
)
