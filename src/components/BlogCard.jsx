import React from 'react'
import authorImg from '../assets/images/author.png'

function BlogCard({ post }) {
  return (
    <div className="blog-card">
      <div className="blog-card-banner">
        <img
          src={post.image}
          alt={post.title}
          width="250"
          className="blog-banner-img"
        />
      </div>

      <div className="blog-content-wrapper">
        <button className="blog-topic text-tiny">{post.topic}</button>

        <h3>
          <a href="#" className="h3">{post.title}</a>
        </h3>

        <p className="blog-text">{post.excerpt}</p>

        <div className="wrapper-flex">
          <div className="profile-wrapper">
            <img src={authorImg} alt="Julia Walker" width="50" />
          </div>

          <div className="wrapper">
            <a href="#" className="h4">Julia Walker</a>

            <p className="text-sm">
              <time dateTime={post.dateTime}>{post.dateDisplay}</time>
              <span className="separator"></span>
              <ion-icon name="time-outline"></ion-icon>
              <time dateTime={post.readTime}>{post.readDisplay}</time>
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default BlogCard