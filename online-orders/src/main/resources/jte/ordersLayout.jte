@import gg.jte.Content

@param String title
@param Content content

<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
    <link rel="stylesheet" href="/styles.css">
</head>
<body>
    <nav>
        <a href="/">Home</a>
        <a href="/orders">Orders</a>
        <a href="/Login.html">Log In</a>
<a href="/Register.html">Register</a>
    </nav>

    <main>
        ${content}
    </main>
</body>
</html>