import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}"
  ],
  theme: {
    extend: {
      colors: {
        ink: "#1f2933",
        paper: "#f6f3ec",
        panel: "#fffdf7",
        line: "#d8d1c2",
        ntu: "#155f4e",
        vermilion: "#b33a2d",
        signal: "#245ca8",
        brass: "#9a6a1e"
      },
      boxShadow: {
        rule: "0 1px 0 rgba(31, 41, 51, 0.08)"
      }
    }
  },
  plugins: []
};

export default config;
