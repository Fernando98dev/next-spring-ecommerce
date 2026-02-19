import { countries } from "@/seed/seed-countries";
import { writeFileSync } from "fs";



const outputPath = "./contries.seed.json";

writeFileSync(
    outputPath,
    JSON.stringify(countries, null, 2),
    "utf-8"
);

console.log(`✅ Seed generado en ${outputPath}`);