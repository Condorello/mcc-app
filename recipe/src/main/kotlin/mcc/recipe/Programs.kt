package mcc.recipe

/**
 * Built-in automatic programs. Each one is an ordinary recipe made only of `run` steps, so it goes through the
 * same runner and the same machine limits as any recipe (speed <= 3 while heating, >= 50 g to heat, 99 min).
 * Heating without the blade is speed 0 with a temperature.
 */
object Programs {
    const val TAG_EN = "Programs"
    const val TAG_PT = "Programas"
    const val TAG_IT = "Programmi"
    fun tag(lang: String?) = when (lang) { "pt" -> TAG_PT; "it" -> TAG_IT; else -> TAG_EN }
    /** Photos ship inside the app (app/src/main/assets/programs/, credits in THIRD-PARTY.md). */
    const val ASSET = "asset:programs/"
    /** Programs without a bundled photo yet: they get a drawn cover. */
    private val DRAWN = emptySet<String>()

    fun all(): List<Recipe> = listOf("en", "pt", "it").flatMap { lang -> defs.map { it(Txt(lang)) } }

    /** Cooking programs (shown with the recipes); cleaning is machine care and has its own button. */
    fun cooking(): List<Recipe> = all().filter { !isCleaning(it) }

    /** The everyday cleaning (Home's Clean button). */
    fun cleaning(lang: String): Recipe = all().first { it.id == "program-clean-$lang" }

    /** Everyday and intensive cleaning, for the Programs screen. */
    fun cleanings(lang: String): List<Recipe> = all().filter { isCleaning(it) && it.language == lang }

    fun isCleaning(r: Recipe) = r.id.startsWith("program-clean-")

    private class Txt(val lang: String) {
        fun t(en: String, pt: String, it: String) = when (lang) { "pt" -> pt; "it" -> it; else -> en }
    }

    private fun recipe(x: Txt, id: String, title: String, minutes: Int, ingredients: List<String>, vararg steps: Step, notes: List<String> = emptyList()) = Recipe(
        format = Recipe.FORMAT, id = "program-$id-${x.lang}", title = title, language = x.lang, totalMinutes = minutes,
        image = if (id in DRAWN) null else "$ASSET$id.jpg",
        tags = listOf(x.t(TAG_EN, TAG_PT, TAG_IT)), source = Source(kind = "program"),
        ingredients = listOf(IngredientGroup(items = ingredients.map { Ingredient(it) })), steps = steps.toList(), notes = notes,
    )

    private fun say(text: String) = Step.Instruction(text)

    /**
     * The Monsieur Cuisine steamer (manual 12.2): the deep basket locks onto the bowl in place of the lid, the shallow
     * one only on top of it, and both go on even when only the shallow one holds food, so no steam escapes.
     */
    private fun steamerOn(x: Txt, food: String) = x.t(
        "Put $food in the deep steamer basket (heavier food and meat or fish at the bottom; more on the shallow steamer basket on top). " +
            "Take the lid off the bowl, lock the deep steamer basket onto the bowl in its place (it clicks) and put the steamer lid on.",
        "Coloque $food no acessório para vapor fundo (o mais pesado, a carne e o peixe em baixo; o resto no acessório para vapor plano por cima). " +
            "Tire a tampa do copo, encaixe o acessório para vapor fundo no copo no lugar dela (ouve-se um clique) e coloque a tampa do vapor.", "Metti $food nel cestello vapore profondo (in basso gli alimenti più pesanti, carne e pesce; il resto nel cestello vapore piano, sopra). Togli il coperchio dal boccale, aggancia al suo posto il cestello vapore profondo (fa clic) e metti il coperchio del vapore.")
    private fun steamerOff(x: Txt) = x.t(
        "Open the steamer lid slowly, away from you: the steam is very hot. Then lift the steamer baskets off.",
        "Abra a tampa do vapor devagar, para o lado oposto a si: o vapor queima. Depois retire o acessório para vapor.", "Apri lentamente il coperchio del vapore, lontano da te: il vapore è molto caldo. Poi solleva i cestelli vapore.")
    private fun weigh(text: String, g: Int) = Step.Weigh(text, g)
    private fun run(text: String, vararg s: Segment) = Step.Machine(text, Mode.RUN, s.toList())
    private fun mode(m: Mode, text: String, minutes: Double, temp: Int = 0) = Step.Machine(text, m, listOf(seg(minutes, 0, temp)))
    private fun seg(min: Double, speed: Int, temp: Int = 0, reverse: Boolean = false) = Segment((min * 60).toInt(), speed, temp, reverse)
    private fun sec(s: Int, speed: Int, temp: Int = 0) = Segment(s, speed, temp)

    private fun eggs(x: Txt, kind: String, en: String, pt: String, itn: String, minutes: Int) = recipe(x, "eggs-$kind", x.t("Boiled eggs, $en", "Ovos cozidos, $pt", "Uova, $itn"), minutes + 3,
        listOf(x.t("1 to 6 eggs", "1 a 6 ovos", "Da 1 a 6 uova"), x.t("500 g water", "500 g de água", "500 g di acqua")),
        weigh(x.t("Pour the water into the bowl.", "Deite a água no copo.", "Versa l'acqua nel boccale."), 500),
        say(x.t("Put the eggs in the cooking pot, put it in the bowl and close the lid with the measuring beaker.",
            "Coloque os ovos no acessório de cozer, coloque-o no copo e feche a tampa com o copo de medição.", "Metti le uova nel cestello di cottura, inseriscilo nel boccale e chiudi il coperchio con il misurino.")),
        run(x.t("Cook the eggs (blade off). The time includes bringing the water to the boil.",
            "Cozer os ovos (lâmina parada). O tempo inclui levantar fervura.", "Cuoci le uova (lame ferme). Il tempo include il raggiungimento del bollore."), seg(minutes.toDouble(), 0, 120)),
        say(x.t("Lift the cooking pot out with the spatula hook and cool the eggs in cold water.",
            "Retire o acessório de cozer com o gancho da espátula e arrefeça os ovos em água fria.", "Estrai il cestello di cottura con il gancio della spatola e raffredda le uova in acqua fredda.")),
        notes = listOf(x.t("Times are for medium eggs straight from the fridge. Add a minute for large eggs.",
            "Tempos para ovos médios tirados do frigorífico. Junte um minuto para ovos grandes.", "I tempi valgono per uova medie appena tolte dal frigorifero. Aggiungi un minuto per uova grandi.")))

    private val defs: List<(Txt) -> Recipe> = listOf(
        { x -> eggs(x, "soft", "soft", "moles", "alla coque", 13) },
        { x -> eggs(x, "medium", "medium", "médios", "barzotte", 15) },
        { x -> eggs(x, "hard", "hard", "duros", "ben cotte", 19) },
        { x -> recipe(x, "rice", x.t("White rice", "Arroz branco", "Riso bianco"), 30,
            listOf(x.t("250 g long-grain rice", "250 g de arroz agulha", "250 g di riso a chicco lungo"), x.t("1000 g water", "1000 g de água", "1000 g di acqua"), x.t("1 tsp salt", "1 c. chá de sal", "1 cucchiaino di sale")),
            weigh(x.t("Pour the water into the bowl and add the salt.", "Deite a água no copo e junte o sal.", "Versa l'acqua nel boccale e aggiungi il sale."), 1000),
            say(x.t("Rinse the rice in the cooking pot under the tap, then put it in the bowl and close the lid with the measuring beaker.",
                "Lave o arroz no acessório de cozer em água corrente, coloque-o no copo e feche a tampa com o copo de medição.", "Sciacqua il riso nel cestello di cottura sotto il rubinetto, poi inseriscilo nel boccale e chiudi il coperchio con il misurino.")),
            run(x.t("Cook the rice.", "Cozer o arroz.", "Cuoci il riso."), seg(22.0, 1, 120)),
            say(x.t("Lift the cooking pot out with the spatula hook, let it drain and fluff the rice with a fork.",
                "Retire o acessório de cozer com o gancho da espátula, deixe escorrer e solte o arroz com um garfo.", "Estrai il cestello di cottura con il gancio della spatola, lascia scolare e sgrana il riso con una forchetta."))) },
        { x -> recipe(x, "steam-veg", x.t("Steamed vegetables", "Legumes ao vapor", "Verdure al vapore"), 30,
            listOf(x.t("500 to 800 g vegetables, in even pieces", "500 a 800 g de legumes em pedaços iguais", "Da 500 a 800 g di verdure, a pezzi regolari"), x.t("1000 g water", "1000 g de água", "1000 g di acqua")),
            weigh(x.t("Pour the water into the bowl (up to the first mark, I).", "Deite a água no copo (até à primeira marca, I).", "Versa l'acqua nel boccale (fino alla prima tacca, I)."), 1000),
            say(steamerOn(x, x.t("the vegetables", "os legumes", "le verdure"))),
            mode(Mode.STEAM, x.t("Steam. Firm vegetables (carrots, potatoes) may need 5 minutes more.", "Cozer a vapor. Legumes rijos (cenoura, batata) podem precisar de mais 5 minutos.", "Cuoci a vapore. Le verdure sode (carote, patate) possono richiedere 5 minuti in più."), 25.0, 120),
            say(steamerOff(x))) },
        { x -> recipe(x, "melt-chocolate", x.t("Melt chocolate", "Derreter chocolate", "Sciogliere il cioccolato"), 6,
            listOf(x.t("100 to 400 g chocolate, in pieces", "100 a 400 g de chocolate em pedaços", "Da 100 a 400 g di cioccolato a pezzi")),
            weigh(x.t("Put the chocolate in the bowl (at least 100 g).", "Coloque o chocolate no copo (pelo menos 100 g).", "Metti il cioccolato nel boccale (almeno 100 g)."), 100),
            run(x.t("Grate.", "Ralar.", "Grattugia."), sec(10, 7)),
            run(x.t("Melt gently.", "Derreter lentamente.", "Sciogli delicatamente."), seg(4.0, 2, 50)),
            say(x.t("Scrape down the sides. If it is not fully melted, run 1 more minute at 50 °C, speed 2 in Manual.",
                "Raspe as paredes. Se não estiver todo derretido, mais 1 minuto a 50 °C, velocidade 2, no Manual.", "Raschia le pareti. Se non è del tutto sciolto, prosegui 1 minuto a 50 °C, velocità 2, in Manuale."))) },
        { x -> recipe(x, "smoothie", x.t("Smoothie", "Batido", "Frullato"), 3,
            listOf(x.t("300 to 600 g fruit", "300 a 600 g de fruta", "Da 300 a 600 g di frutta"), x.t("200 to 400 g milk, yoghurt or juice", "200 a 400 g de leite, iogurte ou sumo", "Da 200 a 400 g di latte, yogurt o succo"), x.t("Ice (optional)", "Gelo (opcional)", "Ghiaccio (facoltativo)")),
            say(x.t("Put the fruit and the liquid in the bowl (1 litre at most) and close the lid with the measuring cup in.",
                "Coloque a fruta e o líquido no copo (no máximo 1 litro) e feche a tampa com o copo medidor.", "Metti la frutta e il liquido nel boccale (al massimo 1 litro) e chiudi il coperchio con il misurino inserito.")),
            run(x.t("Blend, speeding up gradually.", "Triturar, aumentando a velocidade aos poucos.", "Frulla aumentando gradualmente la velocità."), sec(10, 4), sec(10, 6), sec(40, 9))) },
        { x -> recipe(x, "proof-dough", x.t("Proof dough", "Levedar massa", "Lievitazione dell'impasto"), 30,
            listOf(x.t("Kneaded yeast dough", "Massa lêveda amassada", "Impasto lievitato già lavorato")),
            say(x.t("Leave the dough in the bowl (at least 50 g), lid on.", "Deixe a massa no copo (pelo menos 50 g), com a tampa.", "Lascia l'impasto nel boccale (almeno 50 g), con il coperchio.")),
            run(x.t("Keep warm while it rises (blade off).", "Manter morno enquanto leveda (lâmina parada).", "Tieni al tiepido mentre lievita (lame ferme)."), seg(30.0, 0, 37)),
            say(x.t("If it has not doubled, repeat the step.", "Se ainda não dobrou de volume, repita o passo.", "Se non è raddoppiato, ripeti il passaggio."))) },
        // the Monsieur Cuisine Smart's long programs: one long low-temperature run (Settings → Machine → Long programs)
        { x -> recipe(x, "slow-cook", x.t("Slow cooking, 4 hours", "Cozedura lenta, 4 horas", "Cottura lenta, 4 ore"), 250,
            listOf(x.t("Meat and vegetables in pieces, with stock or water to cover (1 to 2 kg in total)",
                "Carne e legumes em pedaços, com caldo ou água a cobrir (1 a 2 kg no total)", "Carne e verdure a pezzi, con brodo o acqua a coprire (da 1 a 2 kg in totale)")),
            say(x.t("Put everything in the bowl: the liquid must cover it. Close the lid with the measuring cup in.",
                "Coloque tudo no copo: o líquido tem de cobrir. Feche a tampa com o copo medidor.", "Metti tutto nel boccale: il liquido deve coprire. Chiudi il coperchio con il misurino inserito.")),
            run(x.t("Slow cook at 90 °C, stirring gently in reverse.", "Cozer lentamente a 90 °C, mexendo devagar em inverso.", "Cuoci lentamente a 90 °C, mescolando piano in senso antiorario."),
                seg(240.0, 1, 90, reverse = true)),
            say(x.t("Season and serve. Tougher cuts (beef cheek, shoulder) like 6 hours: run the step again for 2 more.",
                "Tempere e sirva. Cortes mais rijos (bochecha, pá) gostam de 6 horas: repita o passo mais 2.", "Regola di sale e servi. I tagli più duri (guancia, spalla) richiedono 6 ore: ripeti il passaggio per altre 2.")),
            notes = listOf(x.t("Needs Long programs on (Settings → Machine). Stay nearby the first time.",
                "Precisa de Programas longos ligados (Definições → Máquina). Fique por perto da primeira vez.", "Richiede i Programmi lunghi attivi (Impostazioni → Macchina). La prima volta resta nei paraggi."))) },
        { x -> recipe(x, "sous-vide", x.t("Sous-vide, 60 °C", "Sous-vide, 60 °C", "Sottovuoto, 60 °C"), 100,
            listOf(x.t("Chicken breast, fish or pork, vacuum-sealed (up to 600 g)", "Peito de frango, peixe ou porco embalado em vácuo (até 600 g)", "Petto di pollo, pesce o maiale sottovuoto (fino a 600 g)"),
                x.t("1500 g warm water", "1500 g de água morna", "1500 g di acqua tiepida")),
            weigh(x.t("Pour the warm water into the bowl.", "Deite a água morna no copo.", "Versa l'acqua tiepida nel boccale."), 1500),
            say(x.t("Put the sealed bags in the simmering basket (they must not touch the blade), put it in the bowl and close the lid.",
                "Coloque os sacos no cesto (não podem tocar na lâmina), ponha o cesto no copo e feche a tampa.", "Metti i sacchetti sigillati nel cestello di cottura (non devono toccare le lame), inseriscilo nel boccale e chiudi il coperchio.")),
            run(x.t("Cook gently at 60 °C (blade off).", "Cozinhar suavemente a 60 °C (lâmina parada).", "Cuoci delicatamente a 60 °C (lame ferme)."), seg(90.0, 0, 60)),
            say(x.t("Take the bags out, open them and sear the meat briefly in a very hot pan.",
                "Retire os sacos, abra-os e sele a carne rapidamente numa frigideira bem quente.", "Togli i sacchetti, aprili e rosola brevemente la carne in una padella molto calda.")),
            notes = listOf(x.t("The machine holds 60 °C (its heat levels go in 5 °C steps). Needs Long programs on (Settings → Machine).",
                "A máquina mantém 60 °C (os níveis de calor vão de 5 em 5 °C). Precisa de Programas longos ligados (Definições → Máquina).", "La macchina mantiene 60 °C (i livelli di calore vanno di 5 in 5 °C). Richiede i Programmi lunghi attivi (Impostazioni → Macchina)."))) },
        { x -> recipe(x, "yoghurt", x.t("Yoghurt", "Iogurte", "Yogurt"), 560,
            listOf(x.t("1000 g milk", "1000 g de leite", "1000 g di latte"), x.t("150 g plain yoghurt with live cultures", "150 g de iogurte natural com culturas vivas", "150 g di yogurt bianco con fermenti vivi")),
            weigh(x.t("Pour the milk into the bowl.", "Deite o leite no copo.", "Versa il latte nel boccale."), 1000),
            run(x.t("Heat the milk to 90 °C.", "Aquecer o leite a 90 °C.", "Scalda il latte a 90 °C."), seg(12.0, 2, 90)),
            say(x.t("Take the measuring cup out and let the milk cool to about 40 °C (about 45 minutes; the screen shows the bowl temperature).",
                "Tire o copo medidor e deixe o leite arrefecer até cerca de 40 °C (uns 45 minutos; o ecrã mostra a temperatura do copo).", "Togli il misurino e lascia raffreddare il latte fino a circa 40 °C (circa 45 minuti; lo schermo mostra la temperatura del boccale).")),
            weigh(x.t("Add the yoghurt.", "Junte o iogurte.", "Aggiungi lo yogurt."), 150),
            run(x.t("Stir in.", "Misturar.", "Mescola."), sec(10, 3)),
            run(x.t("Ferment at 37 °C for 8 hours (blade off). Don't open the lid.", "Fermentar a 37 °C durante 8 horas (lâmina parada). Não abra a tampa.", "Fai fermentare a 37 °C per 8 ore (lame ferme). Non aprire il coperchio."),
                seg(480.0, 0, 37)),
            say(x.t("Pour into jars and chill for at least 4 hours: it thickens in the fridge.",
                "Passe para frascos e leve ao frigorífico pelo menos 4 horas: engrossa no frio.", "Versa nei vasetti e metti in frigorifero almeno 4 ore: si addensa al freddo.")),
            notes = listOf(x.t("Needs Long programs on (Settings → Machine). Keep 2 tbsp as the starter for the next batch.",
                "Precisa de Programas longos ligados (Definições → Máquina). Guarde 2 colheres como fermento para a próxima vez.", "Richiede i Programmi lunghi attivi (Impostazioni → Macchina). Conserva 2 cucchiai come starter per la volta successiva."))) },
        { x -> recipe(x, "puree", x.t("Purée", "Puré", "Purè"), 3,
            listOf(x.t("300 to 1500 g cooked vegetables, fruit or soup", "300 a 1500 g de legumes cozidos, fruta ou sopa", "Da 300 a 1500 g di verdure cotte, frutta o zuppa")),
            say(x.t("Put the cooked food in the bowl and close the lid with the measuring cup in. Let very hot food cool a little first.",
                "Coloque os alimentos cozidos no copo e feche a tampa com o copo medidor. Deixe arrefecer um pouco o que estiver muito quente.", "Metti il cibo cotto nel boccale e chiudi il coperchio con il misurino inserito. Lascia prima intiepidire il cibo molto caldo.")),
            run(x.t("Purée, speeding up gradually.", "Triturar, aumentando a velocidade aos poucos.", "Riduci in purè aumentando gradualmente la velocità."), sec(10, 5), sec(10, 7), sec(60, 10))) },
        { x -> recipe(x, "reheat", x.t("Reheat soup or sauce", "Reaquecer sopa ou molho", "Riscaldare zuppa o sugo"), 10,
            listOf(x.t("100 to 1500 g soup or sauce", "100 a 1500 g de sopa ou molho", "Da 100 a 1500 g di zuppa o sugo")),
            say(x.t("Pour the soup or sauce into the bowl (at least 50 g) and close the lid.", "Deite a sopa ou o molho no copo (pelo menos 50 g) e feche a tampa.", "Versa la zuppa o il sugo nel boccale (almeno 50 g) e chiudi il coperchio.")),
            run(x.t("Reheat, stirring.", "Reaquecer, mexendo.", "Riscalda mescolando."), seg(8.0, 2, 90))) },
        // the stock app's three special modes (firmware work modes), copied from its presets; see MachinePlan
        { x -> recipe(x, "knead", x.t("Knead dough", "Amassar massa", "Impastare"), 3,
            listOf(x.t("Dough ingredients, at most 600 g in total (e.g. 300 g flour, 180 g water, 1 tsp salt, 7 g dry yeast)",
                "Ingredientes da massa, no máximo 600 g no total (p. ex. 300 g de farinha, 180 g de água, 1 c. chá de sal, 7 g de fermento seco)", "Ingredienti per l'impasto, al massimo 600 g in totale (es. 300 g di farina, 180 g di acqua, 1 cucchiaino di sale, 7 g di lievito secco)")),
            say(x.t("Put the dough ingredients in the bowl (600 g at most) and close the lid.",
                "Coloque os ingredientes da massa no copo (no máximo 600 g) e feche a tampa.", "Metti gli ingredienti dell'impasto nel boccale (al massimo 600 g) e chiudi il coperchio.")),
            mode(Mode.KNEAD, x.t("Knead: the blade turns back and forth at speed 4.", "Amassar: a lâmina roda nos dois sentidos na velocidade 4.", "Impasta: le lame girano avanti e indietro a velocità 4."), 2.0),
            say(x.t("Tip the dough onto a floured surface. For a smoother dough, knead another 2 minutes.",
                "Vire a massa para uma bancada enfarinhada. Para uma massa mais lisa, amasse mais 2 minutos.", "Rovescia l'impasto su un piano infarinato. Per un impasto più liscio, impasta altri 2 minuti."))) },
        { x -> recipe(x, "brown", x.t("Brown onion and garlic", "Alourar cebola e alho", "Soffritto di cipolla e aglio"), 9,
            listOf(x.t("1 onion (100 g), halved", "1 cebola (100 g) em metades", "1 cipolla (100 g), a metà"), x.t("2 garlic cloves", "2 dentes de alho", "2 spicchi d'aglio"), x.t("30 g olive oil", "30 g de azeite", "30 g di olio d'oliva")),
            say(x.t("Put the onion and garlic in the bowl and close the lid.", "Coloque a cebola e o alho no copo e feche a tampa.", "Metti la cipolla e l'aglio nel boccale e chiudi il coperchio.")),
            run(x.t("Chop.", "Picar.", "Trita."), sec(5, 5)),
            weigh(x.t("Scrape down the sides with the spatula and add the olive oil.", "Raspe as paredes com a espátula e junte o azeite.", "Raschia le pareti con la spatola e aggiungi l'olio d'oliva."), 30),
            mode(Mode.ROAST, x.t("Brown at 130 °C, stirring now and then (the blade turns 5 s every 35 s).",
                "Alourar a 130 °C, mexendo de vez em quando (a lâmina roda 5 s a cada 35 s).", "Rosola a 130 °C, mescolando ogni tanto (le lame girano 5 s ogni 35 s)."), 7.0, 130),
            say(x.t("Ready: carry on with your recipe, or take it out.", "Pronto: continue a receita ou retire.", "Pronto: continua la ricetta oppure toglilo.")),
            notes = listOf(x.t("Browning needs at least 50 g in the bowl.", "Alourar precisa de pelo menos 50 g no copo.", "La rosolatura richiede almeno 50 g nel boccale."))) },
        // id "varoma" kept so the cooking history still finds it
        { x -> recipe(x, "varoma", x.t("Steaming", "Cozer a vapor", "Cottura a vapore"), 25,
            listOf(x.t("1000 g water", "1000 g de água", "1000 g di acqua"), x.t("Food to steam: vegetables, fish, chicken, dumplings…", "Alimentos para cozer a vapor: legumes, peixe, frango…", "Alimenti da cuocere a vapore: verdure, pesce, pollo, ravioli…")),
            weigh(x.t("Pour the water into the bowl (up to the first mark, I).", "Deite a água no copo (até à primeira marca, I).", "Versa l'acqua nel boccale (fino alla prima tacca, I)."), 1000),
            say(steamerOn(x, x.t("the food", "os alimentos", "gli alimenti"))),
            mode(Mode.STEAM, x.t("Steam (steaming program, 120 °C).", "Cozer a vapor (programa de vapor, 120 °C).", "Cuoci a vapore (programma vapore, 120 °C)."), 20.0, 120),
            say(steamerOff(x))) },
        { x -> recipe(x, "clean", x.t("Clean the bowl", "Limpeza do copo", "Pulizia del boccale"), 8,
            listOf(x.t("1000 g warm water", "1000 g de água morna", "1000 g di acqua tiepida"), x.t("1 drop of washing-up liquid", "1 gota de detergente da loiça", "1 goccia di detersivo per piatti"), x.t("500 g clean water to rinse", "500 g de água limpa para enxaguar", "500 g di acqua pulita per risciacquare")),
            say(x.t("Empty the bowl and scrape off any big leftovers.", "Esvazie o copo e retire os restos maiores.", "Svuota il boccale e raschia via i residui più grossi.")),
            weigh(x.t("Pour in the warm water and add one drop of washing-up liquid (more makes foam).",
                "Deite a água morna e junte uma gota de detergente (mais faz espuma).", "Versa l'acqua tiepida e aggiungi una goccia di detersivo (di più fa schiuma)."), 1000),
            say(x.t("Close the lid and put the measuring cup in.", "Feche a tampa e coloque o copo medidor.", "Chiudi il coperchio e inserisci il misurino.")),
            // one step, nothing to do in between: warm soak, then short scrubbing bursts
            run(x.t("Soak warm (3 min), then scrub with short bursts.", "Amolecer a quente (3 min) e depois esfregar com impulsos curtos.", "Ammollo a caldo (3 min), poi strofinamento a brevi impulsi."),
                seg(3.0, 2, 60), sec(10, 5), sec(5, 2), sec(10, 6), sec(5, 2), sec(10, 5)),
            // rinse, so no washing-up liquid is left on the blade for the next recipe
            say(x.t("Pour out the soapy water and put the bowl back.", "Despeje a água com detergente e volte a colocar o copo.", "Butta l'acqua saponata e rimetti il boccale.")),
            weigh(x.t("Pour in clean water.", "Deite água limpa.", "Versa acqua pulita."), 500),
            run(x.t("Rinse.", "Enxaguar.", "Risciacqua."), sec(10, 4), sec(10, 6)),
            say(x.t("Empty the bowl and dry it and the lid. Burnt-on bits on the blade come off with a brush.",
                "Esvazie o copo e seque-o, com a tampa. Restos agarrados às lâminas saem com uma escova.", "Svuota il boccale e asciugalo insieme al coperchio. Le incrostazioni sulle lame vanno via con una spazzola.")),
            notes = listOf(x.t("For burnt-on food, use the intensive cleaning.",
                "Para restos queimados, use a limpeza intensiva.", "Per il cibo bruciato usa la pulizia intensiva."))) },
        { x -> recipe(x, "clean-deep", x.t("Intensive cleaning", "Limpeza intensiva", "Pulizia intensiva"), 12,
            listOf(x.t("1000 g hot water", "1000 g de água quente", "1000 g di acqua calda"), x.t("2 tbsp white vinegar", "2 c. de sopa de vinagre branco", "2 cucchiai di aceto bianco"),
                x.t("500 g clean water to rinse", "500 g de água limpa para enxaguar", "500 g di acqua pulita per risciacquare")),
            say(x.t("Empty the bowl and scrape off what comes away easily.", "Esvazie o copo e retire o que sair com facilidade.", "Svuota il boccale e raschia via ciò che si stacca facilmente.")),
            weigh(x.t("Pour in the hot water and add the vinegar (no washing-up liquid).",
                "Deite a água quente e junte o vinagre (sem detergente).", "Versa l'acqua calda e aggiungi l'aceto (senza detersivo)."), 1000),
            say(x.t("Close the lid and put the measuring cup in.", "Feche a tampa e coloque o copo medidor.", "Chiudi il coperchio e inserisci il misurino.")),
            // a long hot soak loosens burnt-on food; then the same scrubbing bursts, done twice
            run(x.t("Soak hot (8 min), then scrub with short bursts.", "Amolecer bem quente (8 min) e depois esfregar com impulsos curtos.", "Ammollo molto caldo (8 min), poi strofinamento a brevi impulsi."),
                seg(8.0, 2, 80), sec(10, 5), sec(5, 2), sec(10, 6), sec(5, 2), sec(10, 5), sec(5, 2), sec(10, 6), sec(5, 2)),
            say(x.t("Pour out the water and put the bowl back.", "Despeje a água e volte a colocar o copo.", "Butta l'acqua e rimetti il boccale.")),
            weigh(x.t("Pour in clean water.", "Deite água limpa.", "Versa acqua pulita."), 500),
            run(x.t("Rinse.", "Enxaguar.", "Risciacqua."), sec(10, 4), sec(10, 6)),
            say(x.t("Empty the bowl and dry it and the lid. Anything still stuck to the blade comes off with a brush.",
                "Esvazie o copo e seque-o, com a tampa. O que ainda estiver agarrado às lâminas sai com uma escova.", "Svuota il boccale e asciugalo insieme al coperchio. Ciò che resta attaccato alle lame va via con una spazzola.")),
            notes = listOf(x.t("If it is still not clean, run it once more.", "Se ainda não estiver limpo, repita uma vez.", "Se non è ancora pulito, ripeti una volta."))) },
        { x -> recipe(x, "clean-smell", x.t("Remove smells", "Tirar cheiros", "Eliminare gli odori"), 16,
            listOf(x.t("500 g water", "500 g de água", "500 g di acqua"), x.t("1 lemon, quartered (or 2 tbsp white vinegar)", "1 limão em quartos (ou 2 c. de sopa de vinagre branco)", "1 limone in quarti (o 2 cucchiai di aceto bianco)"),
                x.t("500 g clean water to rinse", "500 g de água limpa para enxaguar", "500 g di acqua pulita per risciacquare")),
            say(x.t("Take the seal out of the lid, wash it with soapy water and put it back: it holds most of the smell.",
                "Tire o vedante da tampa, lave-o com água e detergente e volte a colocá-lo: é ele que guarda a maior parte do cheiro.", "Togli la guarnizione dal coperchio, lavala con acqua e detersivo e rimettila: trattiene gran parte dell'odore.")),
            weigh(x.t("Pour the water into the empty bowl.", "Deite a água no copo vazio.", "Versa l'acqua nel boccale vuoto."), 500),
            say(x.t("Add the lemon quarters (or the vinegar), close the lid and put the measuring cup in.",
                "Junte os quartos de limão (ou o vinagre), feche a tampa e coloque o copo medidor.", "Aggiungi i quarti di limone (o l'aceto), chiudi il coperchio e inserisci il misurino.")),
            // the steam reaches the lid and its seal, where the smell sits
            run(x.t("Chop the lemon, then simmer for 10 minutes: the steam freshens the lid and the seal.",
                "Picar o limão e ferver 10 minutos: o vapor refresca a tampa e o vedante.", "Trita il limone, poi fai sobbollire 10 minuti: il vapore rinfresca coperchio e guarnizione."), sec(5, 5), seg(10.0, 1, 100)),
            say(x.t("Pour out the lemon water and put the bowl back.", "Despeje a água com limão e volte a colocar o copo.", "Butta l'acqua e limone e rimetti il boccale.")),
            weigh(x.t("Pour in clean water.", "Deite água limpa.", "Versa acqua pulita."), 500),
            run(x.t("Rinse.", "Enxaguar.", "Risciacqua."), sec(10, 4), sec(10, 6)),
            say(x.t("Empty the bowl and leave it to dry with the lid off: a closed damp bowl keeps smells.",
                "Esvazie o copo e deixe-o secar sem tampa: um copo húmido e fechado guarda cheiros.", "Svuota il boccale e lascialo asciugare senza coperchio: un boccale umido e chiuso trattiene gli odori."))) },
    )
}
