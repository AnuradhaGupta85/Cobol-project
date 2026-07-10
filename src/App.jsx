import React, { useState } from 'react'
import Header from './components/Header.jsx'
import Hero from './components/Hero.jsx'
import Main from './components/Main.jsx'
import Footer from './components/Footer.jsx'

function App() {
  const [theme, setTheme] = useState('light')

  const toggleTheme = () => {
    setTheme(prev => (prev === 'light' ? 'dark' : 'light'))
  }

  return (
    <div className={`${theme}-theme`}>
      <Header theme={theme} toggleTheme={toggleTheme} />
      <main>
        <Hero />
        <Main />
      </main>
      <Footer />
    </div>
  )
}

export default App