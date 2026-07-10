# SimpleBlog - Julia Walker's Personal Blog (React + Vite)

A fully responsive personal blog website converted from HTML/CSS/JS to ReactJS with Vite.

## Features

- Light / Dark theme toggle
- Responsive layout (mobile, tablet, desktop)
- Mobile navigation menu
- "Load More" blog posts functionality
- Sidebar with topics, tags, social links, and newsletter

## Setup & Run

### Prerequisites
- Node.js >= 16
- npm >= 7

### Install dependencies

```bash
npm install
```

### Start development server

```bash
npm run dev
```

Open [http://localhost:5173](http://localhost:5173) in your browser.

### Build for production

```bash
npm run build
```

### Preview production build

```bash
npm run preview
```

## Project Structure

```
simpleblog/
├── index.html
├── package.json
├── vite.config.js
├── README.md
├── public/
│   └── favicon.ico
└── src/
    ├── main.jsx
    ├── App.jsx
    ├── assets/
    │   ├── css/
    │   │   └── style.css
    │   └── images/
    │       ├── logo-light.svg
    │       ├── logo-dark.svg
    │       ├── hero.png
    │       ├── pattern.png
    │       ├── author.png
    │       ├── blog-1.png  ... blog-10.png
    ├── components/
    │   ├── Header.jsx
    │   ├── Hero.jsx
    │   ├── Main.jsx
    │   ├── BlogCard.jsx
    │   ├── Aside.jsx
    │   └── Footer.jsx
    └── data/
        └── blogPosts.js
```

## Image Placement

Place all original images into `src/assets/images/`:

- `logo-light.svg`
- `logo-dark.svg`
- `hero.png`
- `pattern.png`
- `author.png`
- `blog-1.png` through `blog-10.png`
- `favicon.ico` → also copy to `public/favicon.ico`

## License

Free to use. Credit appreciated.

===IMAGE_PLACEMENTS===
author.png → src/assets/images/author.png
blog-1.png → src/assets/images/blog-1.png
blog-2.png → src/assets/images/blog-2.png
blog-3.png → src/assets/images/blog-3.png
blog-4.png → src/assets/images/blog-4.png
blog-5.png → src/assets/images/blog-5.png
blog-6.png → src/assets/images/blog-6.png
blog-7.png → src/assets/images/blog-7.png
blog-8.png → src/assets/images/blog-8.png
blog-9.png → src/assets/images/blog-9.png
blog-10.png → src/assets/images/blog-10.png
hero.png → src/assets/images/hero.png
logo-dark.svg → src/assets/images/logo-dark.svg
logo-light.svg → src/assets/images/logo-light.svg
pattern.png → src/assets/images/pattern.png
favicon.ico → public/favicon.ico
===END_IMAGE_PLACEMENTS===