package com.lingualeap.data.model

object AppData {
    val availableLanguages = listOf(
        Language("en", "Inglés", "🇺🇸", 0xFF42A5F5),
        Language("fr", "Francés", "🇫🇷", 0xFFEF5350),
        Language("pt", "Portugués", "🇧🇷", 0xFF66BB6A),
        Language("de", "Alemán", "🇩🇪", 0xFFFFB300),
        Language("it", "Italiano", "🇮🇹", 0xFFAB47BC),
        Language("ru", "Ruso", "🇷🇺", 0xFF26A69A),
        Language("ja", "Japonés", "🇯🇵", 0xFF78909C),
        Language("ko", "Coreano", "🇰🇷", 0xFF5C6BC0),
        Language("zh", "Chino", "🇨🇳", 0xFFFF7043)
    )

    val listaDesafios = listOf(
        Challenge(id = "primer_paso", titulo = "Primer Paso", descripcion = "Completa tu primera lección", recompensaXp = 50, icono = "🌱"),
        Challenge(id = "racha_3", titulo = "Constancia", descripcion = "Mantén una racha de 3 días", recompensaXp = 100, icono = "🔥"),
        Challenge(id = "maestro_xp", titulo = "Maestro de XP", descripcion = "Acumula tus primeros 100 XP", recompensaXp = 150, icono = "⚡")
    )

    data class CategoryWord(val word: String = "", val translation: String = "", val phonetic: String = "")

    val glossaryViajes = listOf(CategoryWord("Passport", "Pasaporte", "/ˈpæspɔːrt/"), CategoryWord("Airport", "Aeropuerto", "/ˈerpɔːrt/"), CategoryWord("Hotel", "Hotel", "/hoʊˈtɛl/"), CategoryWord("Flight", "Vuelo", "/flaɪt/"), CategoryWord("Ticket", "Boleto", "/ˈtɪkɪt/"))
    val glossaryComida = listOf(CategoryWord("Bread", "Pan", "/brɛd/"), CategoryWord("Water", "Agua", "/ˈwɔːtər/"), CategoryWord("Apple", "Manzana", "/ˈæpəl/"), CategoryWord("Coffee", "Café", "/ˈkɔːfi/"), CategoryWord("Milk", "Leche", "/mɪlk/"))
    val glossaryCultura = listOf(CategoryWord("Museum", "Museo", "/mjuːˈziːəm/"), CategoryWord("Art", "Arte", "/ɑːrt/"), CategoryWord("History", "Historia", "/ˈhɪstəri/"), CategoryWord("Music", "Música", "/ˈmjuːzɪk/"))
    val glossaryNegocios = listOf(CategoryWord("Meeting", "Reunión", "/ˈmiːtɪŋ/"), CategoryWord("Office", "Oficina", "/ˈɒfɪs/"), CategoryWord("Success", "Éxito", "/səkˈsɛs/"), CategoryWord("Company", "Empresa", "/ˈkʌmpəni/"))
    val glossaryHogar = listOf(CategoryWord("House", "Casa", "/haʊs/"), CategoryWord("Kitchen", "Cocina", "/ˈkɪtʃɪn/"), CategoryWord("Bed", "Cama", "/bɛd/"), CategoryWord("Table", "Mesa", "/ˈteɪbəl/"))
    val glossaryTransporte = listOf(CategoryWord("Car", "Coche", "/kɑːr/"), CategoryWord("Bus", "Autobús", "/bʌs/"), CategoryWord("Train", "Tren", "/treɪn/"), CategoryWord("Bike", "Bici", "/baɪk/"))
    val glossaryRopa = listOf(CategoryWord("Shirt", "Camisa", "/ʃɜːrt/"), CategoryWord("Pants", "Pantalones", "/pænts/"), CategoryWord("Shoes", "Zapatos", "/ʃuːz/"), CategoryWord("Hat", "Sombrero", "/hæt/"))
    val glossaryFrases = listOf(CategoryWord("How are you?", "¿Cómo estás?", "/haʊ ɑːr juː/"), CategoryWord("Good morning", "Buenos días", "/ɡʊd ˈmɔːrnɪŋ/"), CategoryWord("See you later", "Nos vemos luego", "/siː juː ˈleɪtər/"))
    
    val listBadges = listOf(Badge(id = "early_bird", name = "Madrugador", description = "Practica antes de las 8 AM", emoji = "🌅", category = BadgeCategory.STREAK, requirement = 1))
    val wordOfTheDay = CategoryWord("Knowledge", "Conocimiento", "/ˈnɒlɪdʒ/")
    val allWordsList = glossaryViajes + glossaryComida + glossaryCultura + glossaryNegocios + glossaryHogar + glossaryTransporte + glossaryRopa + glossaryFrases

    fun findWordData(word: String): CategoryWord? = allWordsList.find { it.word.equals(word, ignoreCase = true) }

    fun getLessonsForLanguage(langCode: String): List<Lesson> {
        return when (langCode) {
            "en" -> listOf(
                Lesson(
                    id = 1, title = "Saludos Diarios", emoji = "👋", xpReward = 20, 
                    questions = listOf(
                        Question(101, "Alguien te pregunta 'How are you doing?'. ¿Qué respondes?", listOf("I'm doing well, thanks", "I do well", "I am happy"), "I'm doing well, thanks"),
                        Question(102, "Traduce: 'Nice to see you again'", listOf("Gusto en verte de nuevo", "Hola de nuevo", "Adiós amigo"), "Gusto en verte de nuevo"),
                        Question(103, "¿Cómo preguntarías '¿De dónde eres?'?", listOf("Where are you from?", "Who are you?", "How are you?"), "Where are you from?"),
                        Question(104, "Traduce: 'What is your name?'", listOf("¿Cuál es tu nombre?", "¿Cómo te sientes?", "¿Quién eres?"), "¿Cuál es tu nombre?"),
                        Question(105, "Si quieres decir 'Mucho gusto', dices:", listOf("Pleased to meet you", "See you later", "Good night"), "Pleased to meet you"),
                        Question(106, "¿Cómo se dice 'Buenos días'?", listOf("Good morning", "Good night", "Good evening"), "Good morning"),
                        Question(107, "Alguien te dice 'See you later'. Tú respondes:", listOf("Bye!", "Hello!", "Please!"), "Bye!"),
                        Question(108, "Traduce: 'Take care'", listOf("Cuídate", "Cuidado", "Lleva esto"), "Cuídate"),
                        Question(109, "¿Cómo pides 'Por favor' de forma educada?", listOf("Please", "Sorry", "Thanks"), "Please"),
                        Question(110, "Si es de noche y te vas a dormir, dices:", listOf("Good night", "Good evening", "Good afternoon"), "Good night")
                    )
                ),
                Lesson(
                    id = 2, title = "Gente y Amigos", emoji = "😊", xpReward = 25,
                    questions = listOf(
                        Question(201, "Traduce: 'My best friend'", listOf("Mi mejor amigo", "Mi gran hermano", "Mi viejo amigo"), "Mi mejor amigo"),
                        Question(202, "¿Cómo dirías 'Él es muy divertido'?", listOf("He is very funny", "He is very smart", "He is very tall"), "He is very funny"),
                        Question(203, "Traduce: 'She is a kind person'", listOf("Ella es una persona amable", "Ella es una persona feliz", "Ella es una buena persona"), "Ella es una persona amable"),
                        Question(204, "¿Qué significa 'Loyal'?", listOf("Leal", "Local", "Largo"), "Leal"),
                        Question(205, "¿Cómo se dice 'Inteligente'?", listOf("Smart", "Angry", "Brave"), "Smart"),
                        Question(206, "Traduce: 'We are friends'", listOf("Somos amigos", "Somos hermanos", "Estamos felices"), "Somos amigos"),
                        Question(207, "¿Qué significa 'Talkative'?", listOf("Platicador/Hablador", "Tímido", "Callado"), "Platicador/Hablador"),
                        Question(208, "¿Cómo dirías 'Él es honesto'?", listOf("He is honest", "He is fast", "He is strong"), "He is honest"),
                        Question(209, "Traduce: 'They are my colleagues'", listOf("Ellos son mis colegas", "Ellos son mis amigos", "Ellos son mis jefes"), "Ellos son mis colegas"),
                        Question(210, "¿Qué significa 'Brave'?", listOf("Valiente", "Bravo", "Bajo"), "Valiente")
                    )
                ),
                Lesson(
                    id = 3, title = "Planes de Ocio", emoji = "🍿", xpReward = 20,
                    questions = listOf(
                        Question(301, "¿Cómo invitas al cine?", listOf("Let's go to the movies!", "I want to sleep", "Where is the car?"), "Let's go to the movies!"),
                        Question(302, "Traduce: 'Would you like to dance?'", listOf("¿Te gustaría bailar?", "¿Quieres comer?", "¿Vamos a cantar?"), "¿Te gustaría bailar?"),
                        Question(303, "¿Cómo se dice 'Fiesta'?", listOf("Party", "Park", "Play"), "Party"),
                        Question(304, "Traduce: 'I want to go out tonight'", listOf("Quiero salir esta noche", "Quiero dormir hoy", "Quiero comer ahora"), "Quiero salir esta noche"),
                        Question(305, "¿Qué significa 'Free time'?", listOf("Tiempo libre", "Tiempo caro", "Sin tiempo"), "Tiempo libre"),
                        Question(306, "¿Cómo se dice 'Concierto'?", listOf("Concert", "Cinema", "Theater"), "Concert"),
                        Question(307, "Traduce: 'Let's eat out'", listOf("Comamos fuera", "Hagamos comida", "Vende comida"), "Comamos fuera"),
                        Question(308, "¿Qué significa 'Weekend'?", listOf("Fin de semana", "Día laborable", "Mes"), "Fin de semana"),
                        Question(309, "¿Cómo se dice 'Divertirse'?", listOf("Have fun", "Have time", "Have money"), "Have fun"),
                        Question(310, "Traduce: 'Are you free on Saturday?'", listOf("¿Estás libre el sábado?", "¿Estás ocupado hoy?", "¿Qué haces mañana?"), "¿Estás libre el sábado?")
                    )
                ),
                Lesson(
                    id = 5, title = "Pidiendo un Café", emoji = "☕", xpReward = 30, description = "Aprende a pedir tu bebida favorita.",
                    questions = listOf(
                        Question(501, "¿Cómo dirías 'Quiero un café grande, por favor'?", listOf("I'd like a large coffee, please", "I want a small water", "Coffee is black"), "I'd like a large coffee, please"),
                        Question(502, "Traduce: 'With milk and sugar'", listOf("Con leche y azúcar", "Sin leche ni miel", "Café solo"), "Con leche y azúcar"),
                        Question(503, "¿Cómo pides 'La cuenta, por favor'?", listOf("Can I have the check, please?", "Where is the bill?", "The table, please"), "Can I have the check, please?"),
                        Question(504, "¿Qué significa 'To take away'?", listOf("Para llevar", "Para aquí", "Sin azúcar"), "Para llevar"),
                        Question(505, "Traduce: 'A cup of tea'", listOf("Una taza de té", "Un vaso de agua", "Un café frío"), "Una taza de té"),
                        Question(506, "Si el camarero te pregunta 'Anything else?', significa:", listOf("¿Algo más?", "¿Qué quieres?", "¿Cómo estás?"), "¿Algo más?"),
                        Question(507, "¿Cómo se dice 'Caliente'?", listOf("Hot", "Cold", "Warm"), "Hot"),
                        Question(508, "Traduce: 'The coffee is delicious'", listOf("El café está delicioso", "El café está frío", "Quiero otro café"), "El café está delicioso"),
                        Question(509, "¿Cómo pides 'Un vaso de agua'?", listOf("A glass of water", "A cup of tea", "A bottle of juice"), "A glass of water"),
                        Question(510, "Traduce: 'Keep the change'", listOf("Quédese con el cambio", "Dame mi dinero", "La cuenta es cara"), "Quédese con el cambio")
                    )
                ),
                Lesson(
                    id = 6, title = "Viajes y Vuelos", emoji = "✈️", xpReward = 30,
                    questions = listOf(
                        Question(601, "¿Dónde está mi pasaporte?", listOf("Where is my passport?", "Where is my hotel?", "Where is my car?"), "Where is my passport?"),
                        Question(602, "¿Cómo se dice 'Vuelo'?", listOf("Flight", "Light", "Right"), "Flight"),
                        Question(603, "Traduce: 'I need to check my bags'", listOf("Necesito registrar mis maletas", "Necesito comprar un boleto", "Busco la puerta de embarque"), "Necesito registrar mis maletas"),
                        Question(604, "¿Qué significa 'Gate'?", listOf("Puerta de embarque", "Gato", "Calle"), "Puerta de embarque"),
                        Question(605, "¿Cómo se dice 'Tarjeta de embarque'?", listOf("Boarding pass", "Ticket", "Passport"), "Boarding pass"),
                        Question(606, "Traduce: 'Window seat'", listOf("Asiento de ventana", "Asiento de pasillo", "Asiento trasero"), "Asiento de ventana"),
                        Question(607, "¿Qué significa 'Pilot'?", listOf("Piloto", "Pasajero", "Maletero"), "Piloto"),
                        Question(608, "¿Cómo se dice 'Aterrizar'?", listOf("To land", "To fly", "To run"), "To land"),
                        Question(609, "Traduce: 'Enjoy your flight'", listOf("Disfruta tu vuelo", "Buen viaje", "Hola"), "Disfruta tu vuelo"),
                        Question(610, "¿Qué significa 'Arrivals'?", listOf("Llegadas", "Salidas", "Baños"), "Llegadas")
                    )
                ),
                Lesson(
                    id = 7, title = "Hogar y Familia", emoji = "🏠", xpReward = 20,
                    questions = listOf(
                        Question(701, "¿Cómo se dice 'Casa'?", listOf("House", "Office", "School"), "House"),
                        Question(702, "¿Qué significa 'My parents'?", listOf("Mis padres", "Mis parientes", "Mis primos"), "Mis padres"),
                        Question(703, "Traduce: 'My brother is younger than me'", listOf("Mi hermano es menor que yo", "Mi hermano es mayor que yo", "Mi primo es pequeño"), "Mi hermano es menor que yo"),
                        Question(704, "¿Cómo se dice 'Cocina'?", listOf("Kitchen", "Bedroom", "Garden"), "Kitchen"),
                        Question(705, "Traduce: 'The living room is large'", listOf("La sala es grande", "El baño está limpio", "La casa es vieja"), "La sala es grande"),
                        Question(706, "¿Qué significa 'Sister-in-law'?", listOf("Cuñada", "Hermana", "Tía"), "Cuñada"),
                        Question(707, "¿Cómo se dice 'Abuelo'?", listOf("Grandfather", "Grandmother", "Uncle"), "Grandfather"),
                        Question(708, "Traduce: 'I live with my family'", listOf("Vivo con mi familia", "Tengo una familia", "Amo a mi familia"), "Vivo con mi familia"),
                        Question(709, "¿Qué significa 'Garden'?", listOf("Jardín", "Garaje", "Patio"), "Jardín"),
                        Question(710, "Traduce: 'My bedroom is upstairs'", listOf("Mi cuarto está arriba", "Mi casa es pequeña", "Mi cama es suave"), "Mi cuarto está arriba")
                    )
                ),
                Lesson(
                    id = 8, title = "Desafío Final", emoji = "🏆", xpReward = 50,
                    questions = listOf(
                        Question(801, "Traduce: 'It's a pleasure to meet you'", listOf("Es un placer conocerte", "Hola, ¿cómo estás?", "Adiós, buen día"), "Es un placer conocerte"),
                        Question(802, "¿Cómo se dice 'La cuenta, por favor'?", listOf("The bill, please", "A coffee, please", "I am hungry"), "The bill, please"),
                        Question(803, "Traduce: 'I'm going on vacation'", listOf("Me voy de vacaciones", "Voy al trabajo", "Quiero descansar"), "Me voy de vacaciones"),
                        Question(804, "¿Qué significa 'Always'?", listOf("Siempre", "Nunca", "A veces"), "Siempre"),
                        Question(805, "¿Cómo se dice 'Mañana'?", listOf("Tomorrow", "Today", "Yesterday"), "Tomorrow"),
                        Question(806, "Traduce: 'Where is the nearest hospital?'", listOf("¿Dónde está el hospital más cercano?", "¿Dónde está la escuela?", "¿Cómo llego al hotel?"), "¿Dónde está el hospital más cercano?"),
                        Question(807, "¿Qué significa 'You're welcome'?", listOf("De nada", "Bienvenido", "Gracias"), "De nada"),
                        Question(808, "Traduce: 'A glass of cold water'", listOf("Un vaso de agua fría", "Una taza de café caliente", "Un refresco"), "Un vaso de agua fría"),
                        Question(809, "¿Cómo se dice 'Ayuda'?", listOf("Help", "Run", "Stop"), "Help"),
                        Question(810, "Traduce: 'I want to speak English fluently'", listOf("Quiero hablar inglés con fluidez", "Estudio inglés hoy", "Hablo un poco de inglés"), "Quiero hablar inglés con fluidez")
                    )
                )
            )
            else -> emptyList()
        }
    }
}
