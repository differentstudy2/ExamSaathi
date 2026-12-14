package com.example.data.model

data class MapPointingItem(
    val id: String,
    val subject: String, // "geography" or "history"
    val nameBn: String,
    val nameEn: String,
    val hintBn: String,
    val hintEn: String,
    val categoryBn: String,
    val categoryEn: String,
    /** Normalized X (0f..1f) on India map canvas */
    val normX: Float,
    /** Normalized Y (0f..1f) on India map canvas */
    val normY: Float
)

data class FormulaSheetItem(
    val id: String,
    val subjectKey: String, // "math", "physics", "biology"
    val chapterBn: String,
    val chapterEn: String,
    val titleBn: String,
    val titleEn: String,
    val formula: String,
    val noteBn: String,
    val noteEn: String
)

object MapAndFormulaRepository {

    val mapPoints: List<MapPointingItem> = listOf(
        // WBBSE Geography Map Pointing (10 Marks High-Yield)
        MapPointingItem(
            id = "geo_kanchenjunga",
            subject = "geography",
            nameBn = "কাঞ্চনজঙ্ঘা শৃঙ্গ",
            nameEn = "Mt. Kanchenjunga",
            hintBn = "সিকিম-নেপাল সীমান্তে অবস্থিত ভারতের উচ্চতম হিমালয় শৃঙ্গ (৮৫৮৬ মি.)।",
            hintEn = "Located on the Sikkim–Nepal border (8,586 m), highest Himalayan peak in India.",
            categoryBn = "পর্বত ও শৃঙ্গ",
            categoryEn = "Peaks & Ranges",
            normX = 0.69f,
            normY = 0.34f
        ),
        MapPointingItem(
            id = "geo_aravalli",
            subject = "geography",
            nameBn = "আরাবল্লী পর্বত",
            nameEn = "Aravalli Range",
            hintBn = "রাজস্থানের মধ্য দিয়ে বিস্তৃত ভারতের প্রাচীনতম ভঙ্গিল পর্বত (সর্বোচ্চ শৃঙ্গ গুরুশিখর)।",
            hintEn = "India's oldest fold mountain range running diagonally across Rajasthan.",
            categoryBn = "পর্বত ও শৃঙ্গ",
            categoryEn = "Peaks & Ranges",
            normX = 0.30f,
            normY = 0.40f
        ),
        MapPointingItem(
            id = "geo_thar",
            subject = "geography",
            nameBn = "থর মরুভূমি",
            nameEn = "Thar Desert",
            hintBn = "পশ্চিম রাজস্থানে অবস্থিত ভারতের বৃহত্তম উষ্ণ মরুভূমি (মরুস্থলী)।",
            hintEn = "Great Indian Desert located in western Rajasthan along the western border.",
            categoryBn = "ভূপ্রকৃতি",
            categoryEn = "Physiography",
            normX = 0.21f,
            normY = 0.38f
        ),
        MapPointingItem(
            id = "geo_narmada",
            subject = "geography",
            nameBn = "নর্মদা নদী",
            nameEn = "Narmada River",
            hintBn = "অমরকণ্টক থেকে উৎপন্ন হয়ে গ্রস্ত উপত্যকা দিয়ে আরব সাগরে পতিত পশ্চিমবাহিনী নদী।",
            hintEn = "West-flowing rift-valley river draining into the Arabian Sea via Gujarat.",
            categoryBn = "নদ-নদী",
            categoryEn = "Rivers",
            normX = 0.35f,
            normY = 0.54f
        ),
        MapPointingItem(
            id = "geo_chilika",
            subject = "geography",
            nameBn = "চিল্কা হ্রদ",
            nameEn = "Chilika Lake",
            hintBn = "ওড়িশা উপকূলে অবস্থিত ভারতের বৃহত্তম উপহ্রদ (লবণাক্ত জলের লেগুন)।",
            hintEn = "India's largest brackish water lagoon on the Odisha coast.",
            categoryBn = "হ্রদ ও উপকূল",
            categoryEn = "Lakes & Coasts",
            normX = 0.61f,
            normY = 0.59f
        ),
        MapPointingItem(
            id = "geo_loktak",
            subject = "geography",
            nameBn = "লোকটাক হ্রদ",
            nameEn = "Loktak Lake",
            hintBn = "মণিপুরে অবস্থিত উত্তর-পূর্ব ভারতের বৃহত্তম স্বাদু জলের হ্রদ (ফুমডি ভাসমান দ্বীপ)।",
            hintEn = "Largest freshwater lake in Northeast India located in Manipur.",
            categoryBn = "হ্রদ ও উপকূল",
            categoryEn = "Lakes & Coasts",
            normX = 0.84f,
            normY = 0.44f
        ),
        MapPointingItem(
            id = "geo_sundarban",
            subject = "geography",
            nameBn = "সুন্দরবন (ম্যানগ্রোভ অরণ্য)",
            nameEn = "Sundarbans Mangrove",
            hintBn = "পশ্চিমবঙ্গের দক্ষিণ উপকূলে গঙ্গা-ব্রহ্মপুত্র বদ্বীপে অবস্থিত বিশ্বের বৃহত্তম ম্যানগ্রোভ অরণ্য।",
            hintEn = "World's largest mangrove forest in the Ganga-Brahmaputra delta of southern West Bengal.",
            categoryBn = "স্বাভাবিক উদ্ভিদ",
            categoryEn = "Vegetation",
            normX = 0.69f,
            normY = 0.52f
        ),
        MapPointingItem(
            id = "geo_malabar",
            subject = "geography",
            nameBn = "মালাবার উপকূল",
            nameEn = "Malabar Coast",
            hintBn = "কেরালার পশ্চিম উপকূল, যেখানে কয়াল ও ভারতের প্রথম মৌসুমি বৃষ্টিপাত দেখা যায়।",
            hintEn = "Kerala's southwestern coastline famous for backwaters (kayals) and early monsoon onset.",
            categoryBn = "হ্রদ ও উপকূল",
            categoryEn = "Lakes & Coasts",
            normX = 0.34f,
            normY = 0.84f
        ),
        MapPointingItem(
            id = "geo_coromandel",
            subject = "geography",
            nameBn = "করমণ্ডল উপকূল",
            nameEn = "Coromandel Coast",
            hintBn = "তামিলনাড়ুর পূর্ব উপকূল — উত্তর-পূর্ব মৌসুমি বায়ুর প্রভাবে শীতকালে বছরে দুবার বৃষ্টি হয়।",
            hintEn = "Tamil Nadu's eastern coast that receives winter rainfall from the retreating monsoon.",
            categoryBn = "হ্রদ ও উপকূল",
            categoryEn = "Lakes & Coasts",
            normX = 0.46f,
            normY = 0.80f
        ),
        MapPointingItem(
            id = "geo_chotanagpur",
            subject = "geography",
            nameBn = "ছোটনাগপুর মালভূমি",
            nameEn = "Chota Nagpur Plateau",
            hintBn = "ঝাড়খণ্ড ও সংলগ্ন অঞ্চলে অবস্থিত 'ভারতের খনিজ ভাণ্ডার' মালভূমি।",
            hintEn = "Mineral-rich plateau spanning Jharkhand and adjoining states ('Ruhr of India').",
            categoryBn = "ভূপ্রকৃতি",
            categoryEn = "Physiography",
            normX = 0.61f,
            normY = 0.49f
        ),

        // WBBSE History Map Pointing (4 Marks High-Yield)
        MapPointingItem(
            id = "hist_barrackpore",
            subject = "history",
            nameBn = "ব্যারাকপুর (মঙ্গল পাণ্ডে)",
            nameEn = "Barrackpore (1857)",
            hintBn = "১৮৫৭ সালের ২৯ মার্চ মঙ্গল পাণ্ডে এখানেই মহাবিদ্রোহের প্রথম বিদ্রোহ ঘোষণা করেন।",
            hintEn = "Near Kolkata, where Mangal Pandey fired the first spark of the 1857 Revolt.",
            categoryBn = "১৮৫৭ মহাবিদ্রোহ",
            categoryEn = "Revolt of 1857",
            normX = 0.68f,
            normY = 0.49f
        ),
        MapPointingItem(
            id = "hist_meerut",
            subject = "history",
            nameBn = "মিরাট (মহাবিদ্রোহের সূচনা)",
            nameEn = "Meerut (1857)",
            hintBn = "১৮৫৭ সালের ১০ মে সিপাহী বিদ্রোহের আনুষ্ঠানিক সূচনা হয়েছিল উত্তরপ্রদেশের মিরাটে।",
            hintEn = "Uttar Pradesh town where the 1857 uprising formally began on 10 May 1857.",
            categoryBn = "১৮৫৭ মহাবিদ্রোহ",
            categoryEn = "Revolt of 1857",
            normX = 0.41f,
            normY = 0.30f
        ),
        MapPointingItem(
            id = "hist_jhansi",
            subject = "history",
            nameBn = "ঝাঁসি (রানি লক্ষ্মীবাঈ)",
            nameEn = "Jhansi (Rani Lakshmibai)",
            hintBn = "১৮৫৭ সালের মহাবিদ্রোহে রানি লক্ষ্মীবাঈয়ের বীরত্বপূর্ণ নেতৃত্বের কেন্দ্র।",
            hintEn = "Historic center led by Rani Lakshmibai during the 1857 Revolt.",
            categoryBn = "১৮৫৭ মহাবিদ্রোহ",
            categoryEn = "Revolt of 1857",
            normX = 0.43f,
            normY = 0.43f
        ),
        MapPointingItem(
            id = "hist_champaran",
            subject = "history",
            nameBn = "চম্পারণ (নীল সত্যাগ্রহ)",
            nameEn = "Champaran (1917)",
            hintBn = "বিহারের চম্পারণে ১৯১৭ সালে গান্ধীজি ভারতে তাঁর প্রথম সত্যাগ্রহ আন্দোলন শুরু করেন।",
            hintEn = "Northern Bihar district where Mahatma Gandhi launched his first Indian Satyagraha (1917).",
            categoryBn = "জাতীয় আন্দোলন",
            categoryEn = "Freedom Movement",
            normX = 0.60f,
            normY = 0.38f
        ),
        MapPointingItem(
            id = "hist_dandi",
            subject = "history",
            nameBn = "ডান্ডি (লবণ সত্যাগ্রহ)",
            nameEn = "Dandi (Salt March 1930)",
            hintBn = "গুজরাট উপকূলের ডান্ডিতে ১৯৩০ সালের ৬ এপ্রিল গান্ধীজি লবণ আইন ভঙ্গ করেন।",
            hintEn = "Coastal village in Gujarat where Gandhi broke the Salt Law on 6 April 1930.",
            categoryBn = "জাতীয় আন্দোলন",
            categoryEn = "Freedom Movement",
            normX = 0.23f,
            normY = 0.56f
        ),
        MapPointingItem(
            id = "hist_junagadh",
            subject = "history",
            nameBn = "জুনাগড় (দেশীয় রাজ্য)",
            nameEn = "Junagadh (Princely State)",
            hintBn = "সৌরাষ্ট্র (গুজরাট)-এর দেশীয় রাজ্য, যা ১৯৪৮ সালে গণভোটের মাধ্যমে ভারতে যুক্ত হয়।",
            hintEn = "Princely state in Gujarat integrated into India via plebiscite in 1948.",
            categoryBn = "স্বাধীনতা-উত্তর ভারত",
            categoryEn = "Post-Independence",
            normX = 0.16f,
            normY = 0.53f
        )
    )

    val formulas: List<FormulaSheetItem> = listOf(
        // Mathematics (WBBSE Madhyamik)
        FormulaSheetItem(
            id = "math_quadratic",
            subjectKey = "math",
            chapterBn = "একচলবিশিষ্ট দ্বিঘাত সমীকরণ",
            chapterEn = "Quadratic Equations",
            titleBn = "শ্রীধর আচার্যের সূত্র",
            titleEn = "Sridhar Acharya Formula",
            formula = "x = (-b ± √(b² - 4ac)) / 2a",
            noteBn = "নিরূপক D = b² - 4ac ≥ 0 হলে বীজদ্বয় বাস্তব হবে।",
            noteEn = "Roots are real when discriminant D = b² - 4ac ≥ 0."
        ),
        FormulaSheetItem(
            id = "math_simple_interest",
            subjectKey = "math",
            chapterBn = "সরল সুদকষা",
            chapterEn = "Simple Interest",
            titleBn = "মোট সরল সুদ (I)",
            titleEn = "Total Simple Interest",
            formula = "I = (P × r × t) / 100   |   A = P + I",
            noteBn = "P = আসল, r = বার্ষিক সুদের হার (%), t = সময় (বছর)।",
            noteEn = "P = Principal, r = Annual rate (%), t = Time in years."
        ),
        FormulaSheetItem(
            id = "math_compound_interest",
            subjectKey = "math",
            chapterBn = "চক্রবৃদ্ধি সুদ",
            chapterEn = "Compound Interest",
            titleBn = "সমূল চক্রবৃদ্ধি (A)",
            titleEn = "Compound Amount",
            formula = "A = P(1 + r/100)ⁿ   |   CI = A - P",
            noteBn = "ষাণ্মাসিক পর্বে সুদের হার r/2 এবং পর্বসংখ্যা 2n হয়।",
            noteEn = "For half-yearly compounding, use rate r/2 and periods 2n."
        ),
        FormulaSheetItem(
            id = "math_sphere_cone",
            subjectKey = "math",
            chapterBn = "পরিমিতি (গোলক ও শঙ্কু)",
            chapterEn = "Mensuration (Sphere & Cone)",
            titleBn = "গোলক ও লম্ব বৃত্তাকার শঙ্কুর আয়তন",
            titleEn = "Volume of Sphere & Cone",
            formula = "V(গোলক) = (4/3)πr³   |   V(শঙ্কু) = (1/3)πr²h",
            noteBn = "শঙ্কুর বক্রতলের ক্ষেত্রফল = πrl, যেখানে l = √(r² + h²)।",
            noteEn = "Curved surface area of cone = πrl, where slant height l = √(r² + h²)."
        ),
        FormulaSheetItem(
            id = "math_trig_identities",
            subjectKey = "math",
            chapterBn = "ত্রিকোণমিতি",
            chapterEn = "Trigonometry",
            titleBn = "ত্রিকোণমিতিক মূল অভেদাবলি",
            titleEn = "Fundamental Trig Identities",
            formula = "sin²θ + cos²θ = 1  |  sec²θ - tan²θ = 1  |  cosec²θ - cot²θ = 1",
            noteBn = "পূরক কোণ: sin(90° - θ) = cosθ, tan(90° - θ) = cotθ।",
            noteEn = "Complementary angles: sin(90° - θ) = cosθ, tan(90° - θ) = cotθ."
        ),
        FormulaSheetItem(
            id = "math_statistics",
            subjectKey = "math",
            chapterBn = "রাশিবিজ্ঞান",
            chapterEn = "Statistics",
            titleBn = "যৌগিক গড় ও মধ্যমা",
            titleEn = "Mean & Median",
            formula = "x̄ = Σ(fᵢxᵢ) / Σfᵢ   |   Median = L + ((N/2 - cf) / f) × h",
            noteBn = "ক্রমবিচ্যুতি পদ্ধতিতে x̄ = a + (Σfᵢuᵢ / Σfᵢ) × h।",
            noteEn = "Step-deviation mean: x̄ = a + (Σfᵢuᵢ / Σfᵢ) × h."
        ),

        // Physical Science (WBBSE Madhyamik)
        FormulaSheetItem(
            id = "phys_ideal_gas",
            subjectKey = "physics",
            chapterBn = "গ্যাসের আচরণ",
            chapterEn = "Behaviour of Gases",
            titleBn = "আদর্শ গ্যাস সমীকরণ",
            titleEn = "Ideal Gas Equation",
            formula = "PV = nRT   |   (P₁V₁)/T₁ = (P₂V₂)/T₂",
            noteBn = "R = 8.314 J·mol⁻¹·K⁻¹ বা 0.082 L·atm·mol⁻¹·K⁻¹; T কেলভিন এককে।",
            noteEn = "R = 8.314 J/mol·K (SI) or 0.082 L·atm/mol·K; T must be in Kelvin."
        ),
        FormulaSheetItem(
            id = "phys_optics",
            subjectKey = "physics",
            chapterBn = "আলো",
            chapterEn = "Light & Optics",
            titleBn = "স্নেলের সূত্র ও লেন্স সমীকরণ",
            titleEn = "Snell's Law & Lens Formula",
            formula = "μ = sin i / sin r   |   1/v - 1/u = 1/f   |   P = 1/f(m)",
            noteBn = "উত্তল লেন্সের ফোকাস দূরত্ব ধনাত্মক (+) ও অবতল লেন্সের ঋণাত্মক (-)।",
            noteEn = "Focal length is positive (+) for convex lens and negative (-) for concave lens."
        ),
        FormulaSheetItem(
            id = "phys_ohm_joule",
            subjectKey = "physics",
            chapterBn = "চলতড়িৎ",
            chapterEn = "Current Electricity",
            titleBn = "ওহমের সূত্র, জুলের সূত্র ও ক্ষমতা",
            titleEn = "Ohm's Law, Joule Heating & Power",
            formula = "V = IR  |  H = I²Rt  |  P = VI = I²R = V²/R",
            noteBn = "1 BOT (1 kWh) = 3.6 × 10⁶ Joule। শ্রেণি সমবায়ে R = R₁ + R₂।",
            noteEn = "1 kWh (1 BOT unit) = 3.6 × 10⁶ Joules. Series: R = R₁ + R₂."
        ),
        FormulaSheetItem(
            id = "phys_organic_series",
            subjectKey = "physics",
            chapterBn = "জৈব রসায়ন",
            chapterEn = "Organic Chemistry",
            titleBn = "অ্যালকেন, অ্যালকিন ও অ্যালকাইন",
            titleEn = "Homologous Series Formulas",
            formula = "অ্যালকেন: CₙH₂ₙ₊₂  |  অ্যালকিন: CₙH₂ₙ  |  অ্যালকাইন: CₙH₂ₙ₋₂",
            noteBn = "কার্যকরী মূলক: -OH (অ্যালকোহল), -CHO (অ্যালডিহাইড), -COOH (কার্বক্সিলিক অ্যাসিড)।",
            noteEn = "Functional groups: -OH (Alcohol), -CHO (Aldehyde), -COOH (Carboxylic Acid)."
        ),

        // Life Science (WBBSE Madhyamik)
        FormulaSheetItem(
            id = "bio_mendel_ratios",
            subjectKey = "biology",
            chapterBn = "বংশগতি",
            chapterEn = "Heredity & Genetics",
            titleBn = "মেন্ডেলের একসংকর ও দ্বিসংকর অনুপাত",
            titleEn = "Mendel's Monohybrid & Dihybrid Ratios",
            formula = "একসংকর: ফিনোটাইপ 3:1, জিনোটাইপ 1:2:1  |  দ্বিসংকর: 9:3:3:1",
            noteBn = "অসম্পূর্ণ প্রকটতায় (সন্ধ্যামালতী) ফিনোটাইপ ও জিনোটাইপ উভয়ই 1:2:1 হয়।",
            noteEn = "In incomplete dominance (Mirabilis jalapa), both ratios are 1:2:1."
        ),
        FormulaSheetItem(
            id = "bio_hormones",
            subjectKey = "biology",
            chapterBn = "জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
            chapterEn = "Control & Coordination",
            titleBn = "উদ্ভিদ ও প্রাণী হরমোন কুইক টেবিল",
            titleEn = "Plant & Animal Hormones Quick Key",
            formula = "অক্সিন (IAA): অগ্রস্থ প্রকটতা | ইনসুলিন (β-কোষ): রক্তে শর্করা কমায়",
            noteBn = "অ্যাড্রিনালিন = জরুরি বা আপৎকালীন হরমোন; জিব্বেরেলিন = পর্বমধ্যের দৈর্ঘ্য বৃদ্ধি।",
            noteEn = "Adrenaline = Emergency hormone; Gibberellin = Internode elongation."
        ),
        FormulaSheetItem(
            id = "bio_cell_division",
            subjectKey = "biology",
            chapterBn = "জীবনের প্রবহমানতা",
            chapterEn = "Continuity of Life",
            titleBn = "মাইটোসিস বনাম মিয়োসিস",
            titleEn = "Mitosis vs Meiosis",
            formula = "মাইটোসিস: 2n → 2n (২টি অপত্য)  |  মিয়োসিস: 2n → n (৪টি অপত্য)",
            noteBn = "ক্রসিং ওভার মিয়োসিস-I এর প্রোফেজ-I এর প্যাকাইটিন উপদশায় ঘটে।",
            noteEn = "Crossing over occurs during Pachytene of Prophase-I in Meiosis-I."
        )
    )
}
