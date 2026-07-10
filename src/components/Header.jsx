import React, { useState } from 'react'
import logoLight from '../assets/images/logo-light.svg'
import logoDark from '../assets/images/logo-dark.svg'

function Header({ theme, toggleTheme }) {
  const [mobileNavOpen, setMobileNavOpen] = useState(false)

  const toggleMobileNav = () => {
    setMobileNavOpen(prev => !prev)
  }

  return (
    <header>
      <div className="container">
        <nav className="navbar">
          <a href="#">
            <img src={logoLight} alt="SimpleBlog logo" width="150" className="logo-light" />
            <img src={logoDark} alt="SimpleBlog logo" width="150" className="logo-dark" />
          </a>

          <div className="btn-group">
            <button
              className={`theme-btn theme-btn-mobile ${theme}`}
              onClick={toggleTheme}
              aria-label="Toggle theme"
            >
              <ion-icon name="moon" class="moon"></ion-icon>
              <ion-icon name="sunny" class="sun"></ion-icon>
            </button>

            <button className="nav-menu-btn" onClick={toggleMobileNav} aria-label="Open menu">
              <ion-icon name="menu-outline"></ion-icon>
            </button>
          </div>

          <div className="flex-wrapper">
            <ul className="desktop-nav">
              <li><a href="#" className="nav-link">Home</a></li>
              <li><a href="#" className="nav-link">About Me</a></li>
              <li><a href="#" className="nav-link">Contact</a></li>
            </ul>

            <button
              className={`theme-btn theme-btn-desktop ${theme}`}
              onClick={toggleTheme}
              aria-label="Toggle theme"
            >
              <ion-icon name="moon" class="moon"></ion-icon>
              <ion-icon name="sunny" class="sun"></ion-icon>
            </button>
          </div>

          <div className={`mobile-nav${mobileNavOpen ? ' active' : ''}`}>
            <button className="nav-close-btn" onClick={toggleMobileNav} aria-label="Close menu">
              <ion-icon name="close-outline"></ion-icon>
            </button>

            <div className="wrapper">
              <p className="h3 nav-title">Main Menu</p>
              <ul>
                <li className="nav-item"><a href="#" className="nav-link">Home</a></li>
                <li className="nav-item"><a href="#" className="nav-link">About Me</a></li>
                <li className="nav-item"><a href="#" className="nav-link">Contact</a></li>
              </ul>
            </div>

            <div>
              <p className="h3 nav-title">Topics</p>
              <ul>
                <li className="nav-item"><a href="#" className="nav-link">Database</a></li>
                <li className="nav-item"><a href="#" className="nav-link">Accessibility</a></li>
                <li className="nav-item"><a href="#" className="nav-link">Web Performance</a></li>
              </ul>
            </div>
          </div>
        </nav>
      </div>
    </header>
  )
}

export default Header