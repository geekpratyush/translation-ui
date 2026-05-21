<result>
  {
    for $b in /books/book
    return <title>{$b/title/text()}</title>
  }
</result>