import { writeFileSync } from "fs";
import { initialData } from '../seed/seed';


const outputPath = "./products.seed.json";

writeFileSync(
    outputPath,
    JSON.stringify(initialData.products, null, 2),
    "utf-8"
);

console.log(`✅ Seed generado en ${outputPath}`);
