@import gg.jte.Content

@param String title
@param Content content

<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
</head>
<body>
    <nav>
        <a href="/">Home</a>
        <a href="/orders">Orders</a>
    </nav>

    <main>
        ${content}
    </main>
</body>
</html>