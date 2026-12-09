@import edu.cwi.data.Order
@import java.util.List
@import java.time.format.DateTimeFormatter

@param List<Order> orders

@template.jte.ordersLayout(
    title = "Orders",
    content = @`
        <h1>My Orders</h1>
        <form method="post" action="/orders">
    <button type="submit">Create Order</button>
</form>

        <table>
            <thead>
                <tr>
                    <th scope="col">Order number</th>
                    <th scope="col">Date</th>
                    <th scope="col">Total</th>
                </tr>
            </thead>
            <tbody>
                @for(var order : orders)
                    <tr>
                        <td>
                            <a href="/orders/${order.getId()}">${order.getId()}</a>
                        </td>
                        <td>${order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a"))}</td>
                        <td>${String.format("$%,.2f", order.getTotalAmount())}</td>
                    </tr>
                @else
                    <tr>
                        <td colspan="3">You have no orders to display.</td>
                    </tr>
                @endfor
            </tbody>
        </table>
    `
)