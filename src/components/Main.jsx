import React, { useState } from 'react'
import BlogCard from './BlogCard.jsx'
import Aside from './Aside.jsx'
import { blogPosts } from '../data/blogPosts.js'

const POSTS_PER_PAGE = 5

function Main() {
  const [visibleCount, setVisibleCount] = useState(POSTS_PER_PAGE)

  const loadMore = () => {
    setVisibleCount(prev => Math.min(prev + POSTS_PER_PAGE, blogPosts.length))
  }

  const visiblePosts = blogPosts.slice(0, visibleCount)

  return (
    <div className="main">
      <div className="container">
        <div className="blog">
          <h2 className="h2">Latest Blog Post</h2>

          <div className="blog-card-group">
            {visiblePosts.map(post => (
              <BlogCard key={post.id} post={post} />
            ))}
          </div>

          {visibleCount < blogPosts.length && (
            <button className="btn load-more" onClick={loadMore}>
              Load More
            </button>
          )}
        </div>

        <Aside />
      </div>
    </div>
  )
}

export default Main