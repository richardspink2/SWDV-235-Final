@import edu.cwi.data.Order
@import edu.cwi.data.OrderItem
@import java.util.List
@import java.time.format.DateTimeFormatter

@param Order order
@param List<OrderItem> items

@template.jte.ordersLayout(
    title = "Order Details",
    content = @`
        <h1>Order ${order.getId()}</h1>

        <p>Date: ${order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a"))}</p>

        <p>Total: ${String.format("$%,.2f", order.getTotalAmount())}</p>
        <h2>Items</h2>

<table>
    <thead>
    <tr>
        <th scope="col">Item</th>
        <th scope="col">Description</th>
        <th scope="col">Price</th>
        <th scope="col">Quantity</th>
        <th scope="col">Total</th>
        <th scope="col">Actions</th>
    </tr>
</thead>
    <tbody>
        @for(var item : items)
            <tr>
                <td>${item.getItemName()}</td>
                <td>${item.getItemDescription()}</td>
                <td>${String.format("$%,.2f", item.getItemPrice())}</td>
                <td>${item.getQuantity()}</td>
                <td>${String.format("$%,.2f", item.getTotal())}</td>
                <td>
    <button type="button" class="delete-item"
            data-item-id="${item.getId()}">Delete</button>
</td>
            </tr>
        @else
            <tr>
                <td colspan="6">This order has no items.</td>
            </tr>
        @endfor
    </tbody>
</table>
<h2>Add Item</h2>

<form method="post" action="/order/items">
    <input type="hidden" name="orderId" value="${order.getId()}">

    <p>
        <label for="itemName">Item name</label>
        <input type="text" id="itemName" name="itemName" required>
    </p>

    <p>
        <label for="itemDescription">Description</label>
        <input type="text" id="itemDescription" name="itemDescription">
    </p>

    <p>
        <label for="itemPrice">Price</label>
        <input type="number" id="itemPrice" name="itemPrice"
               min="0.01" step="0.01" required>
    </p>

    <p>
        <label for="quantity">Quantity</label>
        <input type="number" id="quantity" name="quantity"
               min="1" step="1" value="1" required>
    </p>

    <button type="submit">Add Item</button>
</form>

        <a href="/orders">Back to orders</a>
        <script>
document.querySelectorAll(".delete-item").forEach((button) => {
    button.addEventListener("click", async () => {
        try {
            const response = await fetch("/order/items/" + button.dataset.itemId, {
                method: "DELETE"
            });

            if (response.ok) {
                window.location.reload();
            } else {
                alert("Could not delete the item. Status: " + response.status);
            }
        } catch (error) {
            alert("Could not reach the server. Please try again.");
        }
    });
});
</script>
    `
)