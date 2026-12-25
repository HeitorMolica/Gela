package com.example.organizadorgeladeira.data.model

object DadosMock {
    val itensIniciais = listOf(
        ItemEstoque(
            id = 1,
            nome = "Peito de frango",
            compartimento = Compartimento.FREEZER,
            quantidade = 1.5,
            unidade = UnidadeMedida.QUILO,
            reservado = true,
            motivoReserva = "Almoço de domingo"
        ),
        ItemEstoque(
            id = 2,
            nome = "Leite integral",
            codigoBarras = "7891000100103",
            compartimento = Compartimento.GELADEIRA,
            quantidade = 2.0,
            unidade = UnidadeMedida.LITRO
        ),
        ItemEstoque(
            id = 3,
            nome = "Ovos",
            compartimento = Compartimento.GELADEIRA,
            quantidade = 12.0,
            unidade = UnidadeMedida.UNIDADE
        ),
        ItemEstoque(
            id = 4,
            nome = "Arroz branco",
            compartimento = Compartimento.DESPENSA,
            quantidade = 1.0,
            unidade = UnidadeMedida.PACOTE
        )
    )
    val itensComunsBrasil = listOf(
        // Grãos, massas e básicos de despensa
        ItemCompra(id = 1001, nome = "Arroz branco", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1002, nome = "Feijão carioca", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1003, nome = "Feijão preto", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1004, nome = "Macarrão espaguete", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1005, nome = "Farinha de trigo", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1006, nome = "Farinha de mandioca", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1007, nome = "Fubá", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1008, nome = "Amido de milho", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1009, nome = "Aveia em flocos", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1010, nome = "Tapioca", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1011, nome = "Cuscuz (flocão)", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1012, nome = "Pão de forma", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1013, nome = "Biscoito cream cracker", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1014, nome = "Fermento em pó químico", quantidade = 100.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1015, nome = "Achocolatado em pó", quantidade = 400.0, unidade = UnidadeMedida.GRAMA),

        // Óleos, temperos e condimentos
        ItemCompra(id = 1016, nome = "Óleo de soja", quantidade = 1.0, unidade = UnidadeMedida.LITRO),
        ItemCompra(id = 1017, nome = "Azeite de oliva", quantidade = 500.0, unidade = UnidadeMedida.ML),
        ItemCompra(id = 1018, nome = "Vinagre", quantidade = 750.0, unidade = UnidadeMedida.ML),
        ItemCompra(id = 1019, nome = "Sal refinado", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1020, nome = "Açúcar cristal", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1021, nome = "Café em pó", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1022, nome = "Pimenta-do-reino", quantidade = 50.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1023, nome = "Orégano", quantidade = 20.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1024, nome = "Colorau", quantidade = 100.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1025, nome = "Açafrão (cúrcuma)", quantidade = 50.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1026, nome = "Cominho", quantidade = 50.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1027, nome = "Louro em folha", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1028, nome = "Molho de tomate", quantidade = 1.0, unidade = UnidadeMedida.PACOTE),
        ItemCompra(id = 1029, nome = "Extrato de tomate", quantidade = 300.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1030, nome = "Molho shoyu", quantidade = 150.0, unidade = UnidadeMedida.ML),
        ItemCompra(id = 1031, nome = "Ketchup", quantidade = 400.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1032, nome = "Mostarda", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1033, nome = "Maionese", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),

        // Laticínios, ovos e proteínas
        ItemCompra(id = 1034, nome = "Leite integral", quantidade = 1.0, unidade = UnidadeMedida.LITRO),
        ItemCompra(id = 1035, nome = "Creme de leite", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1036, nome = "Leite condensado", quantidade = 395.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1037, nome = "Manteiga", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1038, nome = "Margarina", quantidade = 500.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1039, nome = "Requeijão cremoso", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1040, nome = "Queijo mussarela", quantidade = 300.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1041, nome = "Presunto", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1042, nome = "Ovos", quantidade = 12.0, unidade = UnidadeMedida.UNIDADE),
        ItemCompra(id = 1043, nome = "Peito de frango", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1044, nome = "Carne moída", quantidade = 0.5, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1045, nome = "Linguiça calabresa", quantidade = 400.0, unidade = UnidadeMedida.GRAMA),

        // Hortifrúti essenciais
        ItemCompra(id = 1046, nome = "Cebola", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1047, nome = "Alho", quantidade = 200.0, unidade = UnidadeMedida.GRAMA),
        ItemCompra(id = 1048, nome = "Tomate", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1049, nome = "Batata inglesa", quantidade = 1.0, unidade = UnidadeMedida.QUILO),
        ItemCompra(id = 1050, nome = "Banana", quantidade = 1.0, unidade = UnidadeMedida.QUILO)
    )

}
