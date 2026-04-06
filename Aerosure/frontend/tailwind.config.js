/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{html,ts}",
  ],
  theme: {
    extend: {
      colors: {
        dark: '#1A0A10',
        darker: '#120812',
        primary: '#8B2252',
        secondary: '#C9A87C',
        accent: '#D4A574',
        glassBorder: 'rgba(139, 34, 82, 0.15)',
        glassBg: 'rgba(253, 248, 240, 0.05)',
        cream: '#FDF8F0',
        creamDark: '#F5EBD8',
        wine: '#7C2D3E',
        wineLight: '#9B3A4A',
        wineDark: '#5C1A2A',
        warmGray: '#6B4F4F',
      },
      fontFamily: {
        sans: ['Outfit', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
