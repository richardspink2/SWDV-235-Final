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
            </tr>
        @else
            <tr>
                <td colspan="5">This order has no items.</td>
            </tr>
        @endfor
    </tbody>
</table>

        <a href="/orders">Back to orders</a>
    `
)