import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    // ── Product list (static data)
    private static final Product[] PRODUCTS = {
            new Product("Espresso", 45, "☕"),
            new Product("Americano", 55, "🫖"),
            new Product("Latte", 65, "🥛"),
            new Product("Cappuccino", 65, "☕"),
    };

    // ── Order state { productName -> quantity }
    private final Map<String, Integer> order = new LinkedHashMap<>();

    // ── UI refs updated on every order change
    private JPanel orderListPanel;
    private JLabel totalLabel;

    // ─────────────────────────────────────────
    public MainFrame() {
        super("Simple POS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        mainPanel.add(buildMenuPanel());
        mainPanel.add(buildOrderPanel());

        this.add(mainPanel);

        refreshOrder();
        setVisible(true);
    }

    // ─────────────────────────────────────────
    // LEFT — menu grid
    // ─────────────────────────────────────────
    private JPanel buildMenuPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (Product product : PRODUCTS) {
            gridPanel.add(createProductCard(product));
        }
        return gridPanel;
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        card.setBackground(Color.WHITE);

        // Emoji as image placeholder
        JLabel imageLabel = new JLabel(product.getEmoji());
        imageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(10));
        card.add(imageLabel);

        // Name
        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(10));
        card.add(nameLabel);

        // Price
        JLabel priceLabel = new JLabel(String.format("฿ %.0f", product.getPrice()));
        priceLabel.setForeground(new Color(46, 125, 50));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(5));
        card.add(priceLabel);

        // Add to Order button
        JButton addButton = new JButton("Add to Order");
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.addActionListener(e -> addToOrder(product));
        card.add(Box.createVerticalStrut(10));
        card.add(addButton);
        card.add(Box.createVerticalStrut(10));

        return card;
    }

    // ─────────────────────────────────────────
    // RIGHT — order summary
    // ─────────────────────────────────────────
    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Title
        JLabel title = new JLabel("Current Order");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);

        // Scrollable order list
        orderListPanel = new JPanel();

        // BoxLayout is vertical box layout to add product to the order list panel.
        orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
        orderListPanel.setBackground(Color.WHITE);
        orderListPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        panel.add(orderListPanel, BorderLayout.CENTER);

        // Bottom: total + buttons
        JPanel bottom = new JPanel(new GridLayout(2, 0, 10, 10));

        totalLabel = new JLabel("Total: ฿ 0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));
        bottom.add(totalLabel);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> {
            order.clear();
            refreshOrder();
        });

        JButton payBtn = new JButton("Pay");
        payBtn.addActionListener(e -> processPayment());

        btnRow.add(clearBtn);
        btnRow.add(payBtn);
        bottom.add(btnRow);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // ─────────────────────────────────────────
    // Order logic
    // ─────────────────────────────────────────
    private void addToOrder(Product product) {
        order.merge(product.getName(), 1, Integer::sum);
        refreshOrder();
    }

    private void refreshOrder() {
        orderListPanel.removeAll();

        double total = 0;

        if (order.isEmpty()) {
            JLabel empty = new JLabel("No items yet");
            empty.setForeground(Color.GRAY);
            empty.setFont(new Font("Arial", Font.ITALIC, 12));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            orderListPanel.add(Box.createVerticalStrut(20));
            orderListPanel.add(empty);
        } else {
            for (Product p : PRODUCTS) {
                if (!order.containsKey(p.getName()))
                    continue;
                int qty = order.get(p.getName());
                double sub = p.getPrice() * qty;
                total += sub;

                // Row: name + qty on left, subtotal on right
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(Color.WHITE);
                row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

                JLabel info = new JLabel(p.getEmoji() + " " + p.getName() + " x" + qty);
                info.setFont(new Font("Arial", Font.PLAIN, 12));

                JLabel price = new JLabel(String.format("฿ %.0f", sub));
                price.setFont(new Font("Arial", Font.BOLD, 12));
                price.setForeground(new Color(46, 125, 50));

                row.add(info, BorderLayout.WEST);
                row.add(price, BorderLayout.EAST);
                orderListPanel.add(row);

                // Divider
                JSeparator sep = new JSeparator();
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                orderListPanel.add(sep);
            }
        }

        totalLabel.setText(String.format("Total: ฿ %.0f", total));
        orderListPanel.revalidate();
        orderListPanel.repaint();
    }

    private void processPayment() {
        if (order.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items in order.", "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double total = 0;
        for (Product p : PRODUCTS) {
            if (order.containsKey(p.getName()))
                total += p.getPrice() * order.get(p.getName());
        }
        JOptionPane.showMessageDialog(this,
                String.format("Payment successful!\nTotal: ฿ %.0f", total),
                "Payment", JOptionPane.INFORMATION_MESSAGE);
        order.clear();
        refreshOrder();
    }
}
