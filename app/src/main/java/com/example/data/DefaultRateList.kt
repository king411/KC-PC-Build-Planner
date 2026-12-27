package com.example.data

object DefaultRateList {
    val parts: List<PartEntity> = listOf(
        // CPUs — Intel (LGA1700)
        PartEntity(name = "Intel Core i3-12100 (4C/8T, iGPU)", category = PartCategories.CPU, brand = "Intel", priceInr = 9200, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = true),
        PartEntity(name = "Intel Core i3-12100F (4C/8T)", category = PartCategories.CPU, brand = "Intel", priceInr = 7400, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = false),
        PartEntity(name = "Intel Core i5-12400 (6C/12T, iGPU)", category = PartCategories.CPU, brand = "Intel", priceInr = 12900, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = true),
        PartEntity(name = "Intel Core i5-12400F (6C/12T)", category = PartCategories.CPU, brand = "Intel", priceInr = 10500, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = false),
        PartEntity(name = "Intel Core i5-13400F (10C/16T)", category = PartCategories.CPU, brand = "Intel", priceInr = 15800, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = false),
        PartEntity(name = "Intel Core i5-14400 (10C/16T, iGPU)", category = PartCategories.CPU, brand = "Intel", priceInr = 19500, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = true),
        PartEntity(name = "Intel Core i5-14600K (14C/20T, iGPU)", category = PartCategories.CPU, brand = "Intel", priceInr = 25900, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = true),
        PartEntity(name = "Intel Core i7-14700K (20C/28T, iGPU)", category = PartCategories.CPU, brand = "Intel", priceInr = 37500, warranty = "3 Years", socket = "LGA1700", hasIntegratedGraphics = true),

        // CPUs — AMD (AM4 & AM5)
        PartEntity(name = "AMD Ryzen 3 3200G (4C/4T, Vega 8 iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 5600, warranty = "3 Years", socket = "AM4", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 5 4600G (6C/12T, Vega 7 iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 7900, warranty = "3 Years", socket = "AM4", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 5 5600GT (6C/12T, iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 11200, warranty = "3 Years", socket = "AM4", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 5 5600 (6C/12T)", category = PartCategories.CPU, brand = "AMD", priceInr = 10900, warranty = "3 Years", socket = "AM4", hasIntegratedGraphics = false),
        PartEntity(name = "AMD Ryzen 7 5700X (8C/16T)", category = PartCategories.CPU, brand = "AMD", priceInr = 15200, warranty = "3 Years", socket = "AM4", hasIntegratedGraphics = false),
        PartEntity(name = "AMD Ryzen 5 7600 (6C/12T, iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 18500, warranty = "3 Years", socket = "AM5", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 5 8600G (6C/12T, 760M iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 17900, warranty = "3 Years", socket = "AM5", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 7 7700 (8C/16T, iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 27800, warranty = "3 Years", socket = "AM5", hasIntegratedGraphics = true),
        PartEntity(name = "AMD Ryzen 7 7800X3D (8C/16T, iGPU)", category = PartCategories.CPU, brand = "AMD", priceInr = 41500, warranty = "3 Years", socket = "AM5", hasIntegratedGraphics = true),

        // Motherboards — LGA1700
        PartEntity(name = "MSI PRO H610M-E DDR4", category = PartCategories.MOTHERBOARD, brand = "MSI", priceInr = 6200, warranty = "3 Years", socket = "LGA1700", ramType = "DDR4", formFactor = "mATX"),
        PartEntity(name = "Gigabyte B760M DS3H DDR4", category = PartCategories.MOTHERBOARD, brand = "Gigabyte", priceInr = 10800, warranty = "3 Years", socket = "LGA1700", ramType = "DDR4", formFactor = "mATX"),
        PartEntity(name = "MSI PRO B760M-A WiFi DDR5", category = PartCategories.MOTHERBOARD, brand = "MSI", priceInr = 15200, warranty = "3 Years", socket = "LGA1700", ramType = "DDR5", formFactor = "mATX"),
        PartEntity(name = "ASUS TUF Gaming Z790-Plus WiFi DDR5", category = PartCategories.MOTHERBOARD, brand = "ASUS", priceInr = 24900, warranty = "3 Years", socket = "LGA1700", ramType = "DDR5", formFactor = "ATX"),

        // Motherboards — AM4 & AM5
        PartEntity(name = "Gigabyte A520M K V2 DDR4", category = PartCategories.MOTHERBOARD, brand = "Gigabyte", priceInr = 4400, warranty = "3 Years", socket = "AM4", ramType = "DDR4", formFactor = "mATX"),
        PartEntity(name = "MSI B450M-A Pro Max II DDR4", category = PartCategories.MOTHERBOARD, brand = "MSI", priceInr = 4900, warranty = "3 Years", socket = "AM4", ramType = "DDR4", formFactor = "mATX"),
        PartEntity(name = "Gigabyte B550M DS3H DDR4", category = PartCategories.MOTHERBOARD, brand = "Gigabyte", priceInr = 8500, warranty = "3 Years", socket = "AM4", ramType = "DDR4", formFactor = "mATX"),
        PartEntity(name = "MSI PRO A620M-E DDR5", category = PartCategories.MOTHERBOARD, brand = "MSI", priceInr = 7900, warranty = "3 Years", socket = "AM5", ramType = "DDR5", formFactor = "mATX"),
        PartEntity(name = "Gigabyte B650M Gaming WiFi DDR5", category = PartCategories.MOTHERBOARD, brand = "Gigabyte", priceInr = 12800, warranty = "3 Years", socket = "AM5", ramType = "DDR5", formFactor = "mATX"),
        PartEntity(name = "MSI MAG B650 Tomahawk WiFi DDR5", category = PartCategories.MOTHERBOARD, brand = "MSI", priceInr = 21900, warranty = "3 Years", socket = "AM5", ramType = "DDR5", formFactor = "ATX"),

        // RAM — DDR4 & DDR5
        PartEntity(name = "Crucial 8GB DDR4 3200MHz", category = PartCategories.RAM, brand = "Crucial", priceInr = 1450, warranty = "5 Years", ramType = "DDR4"),
        PartEntity(name = "Corsair Vengeance LPX 16GB (1x16) DDR4 3200MHz", category = PartCategories.RAM, brand = "Corsair", priceInr = 2750, warranty = "5 Years", ramType = "DDR4"),
        PartEntity(name = "Corsair Vengeance LPX 16GB (2x8) DDR4 3200MHz", category = PartCategories.RAM, brand = "Corsair", priceInr = 3200, warranty = "5 Years", ramType = "DDR4"),
        PartEntity(name = "Corsair Vengeance LPX 32GB (2x16) DDR4 3200MHz", category = PartCategories.RAM, brand = "Corsair", priceInr = 5900, warranty = "5 Years", ramType = "DDR4"),
        PartEntity(name = "Crucial 16GB (1x16) DDR5 5600MHz", category = PartCategories.RAM, brand = "Crucial", priceInr = 4200, warranty = "5 Years", ramType = "DDR5"),
        PartEntity(name = "Corsair Vengeance 32GB (2x16) DDR5 6000MHz", category = PartCategories.RAM, brand = "Corsair", priceInr = 9600, warranty = "5 Years", ramType = "DDR5"),
        PartEntity(name = "G.Skill Ripjaws S5 64GB (2x32) DDR5 5600MHz", category = PartCategories.RAM, brand = "G.Skill", priceInr = 17900, warranty = "5 Years", ramType = "DDR5"),

        // SSD
        PartEntity(name = "Crucial BX500 240GB SATA SSD", category = PartCategories.SSD, brand = "Crucial", priceInr = 1550, warranty = "3 Years"),
        PartEntity(name = "Crucial P3 500GB NVMe Gen3 SSD", category = PartCategories.SSD, brand = "Crucial", priceInr = 2950, warranty = "5 Years"),
        PartEntity(name = "WD Blue SN580 500GB NVMe Gen4 SSD", category = PartCategories.SSD, brand = "WD", priceInr = 3400, warranty = "5 Years"),
        PartEntity(name = "WD Blue SN580 1TB NVMe Gen4 SSD", category = PartCategories.SSD, brand = "WD", priceInr = 5400, warranty = "5 Years"),
        PartEntity(name = "WD Black SN770 1TB NVMe Gen4 SSD", category = PartCategories.SSD, brand = "WD", priceInr = 6400, warranty = "5 Years"),
        PartEntity(name = "Samsung 990 EVO 2TB NVMe Gen4 SSD", category = PartCategories.SSD, brand = "Samsung", priceInr = 12800, warranty = "5 Years"),

        // HDD
        PartEntity(name = "WD Blue 1TB 7200RPM SATA HDD", category = PartCategories.HDD, brand = "WD", priceInr = 3850, warranty = "2 Years"),
        PartEntity(name = "Seagate Barracuda 2TB SATA HDD", category = PartCategories.HDD, brand = "Seagate", priceInr = 5600, warranty = "2 Years"),
        PartEntity(name = "WD Blue 4TB SATA HDD", category = PartCategories.HDD, brand = "WD", priceInr = 8900, warranty = "2 Years"),

        // GPUs (wattage = recommended PSU wattage)
        PartEntity(name = "Zotac GT 730 4GB DDR3 (Multi-Display)", category = PartCategories.GPU, brand = "Zotac", priceInr = 3900, warranty = "3 Years", wattage = 300, gpuLengthMm = 150),
        PartEntity(name = "ASUS GT 1030 2GB GDDR5", category = PartCategories.GPU, brand = "ASUS", priceInr = 6400, warranty = "3 Years", wattage = 300, gpuLengthMm = 173),
        PartEntity(name = "ASUS Dual RX 6500 XT 4GB GDDR6", category = PartCategories.GPU, brand = "ASUS", priceInr = 12900, warranty = "3 Years", wattage = 450, gpuLengthMm = 201),
        PartEntity(name = "Zotac Gaming GTX 1650 4GB GDDR6", category = PartCategories.GPU, brand = "Zotac", priceInr = 13200, warranty = "3 Years", wattage = 450, gpuLengthMm = 160),
        PartEntity(name = "ASUS Dual RX 6600 8GB GDDR6", category = PartCategories.GPU, brand = "ASUS", priceInr = 19800, warranty = "3 Years", wattage = 500, gpuLengthMm = 243),
        PartEntity(name = "Zotac Gaming RTX 3060 Twin Edge 12GB", category = PartCategories.GPU, brand = "Zotac", priceInr = 24900, warranty = "3 Years", wattage = 550, gpuLengthMm = 224),
        PartEntity(name = "Zotac Gaming RTX 4060 Twin Edge 8GB", category = PartCategories.GPU, brand = "Zotac", priceInr = 27900, warranty = "3 Years", wattage = 550, gpuLengthMm = 222),
        PartEntity(name = "Gigabyte RX 7700 XT Gaming OC 12GB", category = PartCategories.GPU, brand = "Gigabyte", priceInr = 39800, warranty = "3 Years", wattage = 650, gpuLengthMm = 302),
        PartEntity(name = "Zotac Gaming RTX 4060 Ti 8GB", category = PartCategories.GPU, brand = "Zotac", priceInr = 36500, warranty = "3 Years", wattage = 600, gpuLengthMm = 226),
        PartEntity(name = "Zotac Gaming RTX 4070 Super Twin Edge 12GB", category = PartCategories.GPU, brand = "Zotac", priceInr = 57500, warranty = "3 Years", wattage = 650, gpuLengthMm = 234),
        PartEntity(name = "Gigabyte RTX 4070 Ti Super Windforce 16GB", category = PartCategories.GPU, brand = "Gigabyte", priceInr = 79500, warranty = "3 Years", wattage = 750, gpuLengthMm = 261),
        PartEntity(name = "MSI RTX 4080 Super Gaming X Trio 16GB", category = PartCategories.GPU, brand = "MSI", priceInr = 104500, warranty = "3 Years", wattage = 850, gpuLengthMm = 337),

        // PSU
        PartEntity(name = "Zebronics Value 450W SMPS", category = PartCategories.PSU, brand = "Zebronics", priceInr = 850, warranty = "2 Years", wattage = 450),
        PartEntity(name = "DeepCool PF450 450W 80+ Standard", category = PartCategories.PSU, brand = "DeepCool", priceInr = 2650, warranty = "3 Years", wattage = 450),
        PartEntity(name = "Cooler Master MWE 550W V2 80+ Bronze", category = PartCategories.PSU, brand = "Cooler Master", priceInr = 3850, warranty = "5 Years", wattage = 550),
        PartEntity(name = "DeepCool PK650D 650W 80+ Bronze", category = PartCategories.PSU, brand = "DeepCool", priceInr = 4650, warranty = "5 Years", wattage = 650),
        PartEntity(name = "Corsair CX750 750W 80+ Bronze", category = PartCategories.PSU, brand = "Corsair", priceInr = 6200, warranty = "5 Years", wattage = 750),
        PartEntity(name = "Corsair RM850e 850W 80+ Gold Modular", category = PartCategories.PSU, brand = "Corsair", priceInr = 10400, warranty = "7 Years", wattage = 850),

        // Cabinets
        PartEntity(name = "Ant Esports Office VS100 mATX Cabinet", category = PartCategories.CABINET, brand = "Ant Esports", priceInr = 1350, warranty = "1 Year", formFactor = "mATX", maxGpuLengthMm = 260),
        PartEntity(name = "Ant Esports ICE-100 Air Mini mATX TG", category = PartCategories.CABINET, brand = "Ant Esports", priceInr = 2850, warranty = "1 Year", formFactor = "mATX", maxGpuLengthMm = 300),
        PartEntity(name = "DeepCool CC560 V2 ATX Mid-Tower TG", category = PartCategories.CABINET, brand = "DeepCool", priceInr = 4150, warranty = "1 Year", formFactor = "ATX", maxGpuLengthMm = 370),
        PartEntity(name = "MSI MAG Forge 120A Airflow ATX", category = PartCategories.CABINET, brand = "MSI", priceInr = 3950, warranty = "1 Year", formFactor = "ATX", maxGpuLengthMm = 330),
        PartEntity(name = "NZXT H5 Flow ATX Mid-Tower TG", category = PartCategories.CABINET, brand = "NZXT", priceInr = 7900, warranty = "2 Years", formFactor = "ATX", maxGpuLengthMm = 365),

        // Coolers
        PartEntity(name = "Stock / Basic Air Cooler", category = PartCategories.COOLER, brand = "Intel/AMD", priceInr = 0, warranty = "Included"),
        PartEntity(name = "DeepCool AG400 ARGB 120mm Air Cooler", category = PartCategories.COOLER, brand = "DeepCool", priceInr = 1950, warranty = "3 Years"),
        PartEntity(name = "DeepCool AG620 Dual Tower Air Cooler", category = PartCategories.COOLER, brand = "DeepCool", priceInr = 3450, warranty = "3 Years"),
        PartEntity(name = "Cooler Master ML240L Core 240mm AIO", category = PartCategories.COOLER, brand = "Cooler Master", priceInr = 5600, warranty = "3 Years"),
        PartEntity(name = "DeepCool LS720 360mm AIO Liquid Cooler", category = PartCategories.COOLER, brand = "DeepCool", priceInr = 9800, warranty = "5 Years"),

        // Monitors
        PartEntity(name = "HP V20 19.5 inch HD+ LED Monitor", category = PartCategories.MONITOR, brand = "HP", priceInr = 5400, warranty = "3 Years"),
        PartEntity(name = "LG 22MP68VQ 22 inch Full HD IPS 75Hz", category = PartCategories.MONITOR, brand = "LG", priceInr = 7200, warranty = "3 Years"),
        PartEntity(name = "Dell SE2422H 24 inch Full HD 75Hz", category = PartCategories.MONITOR, brand = "Dell", priceInr = 8900, warranty = "3 Years"),
        PartEntity(name = "LG UltraGear 24GN65R 24 inch FHD 144Hz IPS", category = PartCategories.MONITOR, brand = "LG", priceInr = 12900, warranty = "3 Years"),
        PartEntity(name = "Gigabyte G27Q 27 inch 2K 144Hz IPS", category = PartCategories.MONITOR, brand = "Gigabyte", priceInr = 19800, warranty = "3 Years"),

        // Peripherals & Extras
        PartEntity(name = "Logitech MK120 Wired Keyboard & Mouse", category = PartCategories.KEYBOARD_MOUSE, brand = "Logitech", priceInr = 1150, warranty = "3 Years"),
        PartEntity(name = "HP KM300F RGB Gaming Keyboard & Mouse", category = PartCategories.KEYBOARD_MOUSE, brand = "HP", priceInr = 1850, warranty = "1 Year"),
        PartEntity(name = "Logitech MK270r Wireless Keyboard & Mouse", category = PartCategories.KEYBOARD_MOUSE, brand = "Logitech", priceInr = 1690, warranty = "3 Years"),
        PartEntity(name = "APC BX600C-IN 600VA Line-Interactive UPS", category = PartCategories.UPS, brand = "APC", priceInr = 3150, warranty = "2 Years"),
        PartEntity(name = "APC BX1100C-IN 1100VA / 660W UPS", category = PartCategories.UPS, brand = "APC", priceInr = 6350, warranty = "2 Years"),
        PartEntity(name = "TP-Link TL-WN823N 300Mbps USB Wi-Fi Adapter", category = PartCategories.WIFI, brand = "TP-Link", priceInr = 550, warranty = "3 Years"),
        PartEntity(name = "TP-Link Archer T3U Dual-Band AC1300 Wi-Fi", category = PartCategories.WIFI, brand = "TP-Link", priceInr = 1490, warranty = "3 Years"),
        PartEntity(name = "Microsoft Windows 11 Home 64-bit DSP Licence", category = PartCategories.WINDOWS, brand = "Microsoft", priceInr = 9500, warranty = "Official Key"),
        PartEntity(name = "Microsoft Windows 11 Pro 64-bit DSP Licence", category = PartCategories.WINDOWS, brand = "Microsoft", priceInr = 13500, warranty = "Official Key"),
    )
}
