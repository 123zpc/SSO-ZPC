import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}"
  ],
  theme: {
    extend: {
      colors: {
        sand: "#f4ecdf",
        ink: "#111111",
        pine: "#15352f",
        bronze: "#bf6f45",
        stone: "#d6c8b8",
        mist: "#f9f5ee"
      },
      fontFamily: {
        display: ["'Cormorant Garamond'", "Georgia", "serif"],
        sans: ["'Space Grotesk'", "'Segoe UI'", "sans-serif"]
      },
      boxShadow: {
        panel: "0 30px 80px rgba(17, 17, 17, 0.12)"
      },
      backgroundImage: {
        "paper-grid": "linear-gradient(rgba(17,17,17,0.05) 1px, transparent 1px), linear-gradient(90deg, rgba(17,17,17,0.05) 1px, transparent 1px)"
      }
    }
  },
  plugins: []
};

export default config;
