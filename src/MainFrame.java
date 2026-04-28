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
            new Product("Mocha", 70, "🍫"),
            new Product("Green Tea", 50, "🍵"),
            new Product("Thai Tea", 55, "🧋"),
            new Product("Croissant", 60, "🥐"),
            new Product("Sandwich", 80, "🥪"),
            new Product("Waffle", 75, "🧇"),
            new Product("Cheesecake", 90, "🍰"),
            new Product("Soda", 40, "🥤"),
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

        add(buildMenuPanel(), BorderLayout.CENTER);
        add(buildOrderPanel(), BorderLayout.EAST);

        setVisible(true);
    }

    // ─────────────────────────────────────────
    // LEFT — menu grid
    // ─────────────────────────────────────────
    private JScrollPane buildMenuPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (Product product : PRODUCTS) {
            gridPanel.add(createProductCard(product));
        }

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        return scrollPane;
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
        panel.setPreferredSize(new Dimension(260, 0));
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY));
        panel.setBackground(Color.WHITE);

        // Title
        JLabel title = new JLabel("Current Order");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        panel.add(title, BorderLayout.NORTH);

        // Scrollable order list
        orderListPanel = new JPanel();
        orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
        orderListPanel.setBackground(Color.WHITE);
        orderListPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JScrollPane scroll = new JScrollPane(orderListPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        // Bottom: total + buttons
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)));

        totalLabel = new JLabel("Total: ฿ 0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));
        bottom.add(totalLabel, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(0, 0, 0));
        clearBtn.setForeground(Color.BLACK);
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(e -> {
            order.clear();
            refreshOrder();
        });

        JButton payBtn = new JButton("Pay");
        payBtn.setBackground(new Color(0, 0, 0));
        payBtn.setForeground(Color.BLACK);
        payBtn.setFocusPainted(false);
        payBtn.addActionListener(e -> processPayment());

        btnRow.add(clearBtn);
        btnRow.add(payBtn);
        bottom.add(btnRow, BorderLayout.SOUTH);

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
