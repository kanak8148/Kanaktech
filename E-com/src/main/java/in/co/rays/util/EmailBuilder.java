package in.co.rays.util;

import java.util.List;

import in.co.rays.bean.OrderBean;
import in.co.rays.bean.OrderItemBean;

public class EmailBuilder {

    private static final String BRAND_NAME = "Outfit Creation";

    private static final String WHITE = "#ffffff";
    private static final String GOLD = "#d4af37";
    private static final String GOLD_DARK = "#b8860b";
    private static final String LIGHT_GOLD = "#f7e3a1";
    private static final String TEXT_GOLD = "#6b5312";

    // user ki value HTML me safe daalne ke liye
    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String money(double amount) {
        return "&#8377; " + String.format("%.2f", amount);
    }

    // section heading
    private static String heading(String text) {
        return "<h3 style='margin:24px 0 10px 0;font-size:14px;color:" + GOLD_DARK + ";"
                + "border-bottom:2px solid " + LIGHT_GOLD + ";padding-bottom:6px;"
                + "text-transform:uppercase;letter-spacing:0.5px;'>" + esc(text) + "</h3>";
    }

    // common layout: header + content + footer
    private static String wrap(String title, String content) {
        StringBuilder sb = new StringBuilder();

        sb.append("<div style='background:").append(WHITE)
          .append(";padding:24px 12px;font-family:Arial,Helvetica,sans-serif;'>");

        sb.append("<div style='max-width:600px;margin:0 auto;background:").append(WHITE)
          .append(";border:1px solid ").append(GOLD)
          .append(";border-radius:10px;overflow:hidden;'>");

        // header
        sb.append("<div style='background:").append(GOLD_DARK).append(";color:").append(WHITE)
          .append(";padding:24px 20px;text-align:center;'>");
        sb.append("<h1 style='margin:0;font-size:24px;letter-spacing:1px;'>")
          .append(esc(BRAND_NAME)).append("</h1>");
        sb.append("<p style='margin:6px 0 0 0;font-size:14px;'>").append(esc(title)).append("</p>");
        sb.append("</div>");

        // content
        sb.append("<div style='padding:24px 24px 8px 24px;color:").append(TEXT_GOLD)
          .append(";font-size:14px;line-height:1.6;'>");
        sb.append(content);
        sb.append("</div>");

        // footer
        sb.append("<div style='background:").append(LIGHT_GOLD).append(";padding:16px;text-align:center;")
          .append("font-size:12px;color:").append(TEXT_GOLD)
          .append(";border-top:2px solid ").append(GOLD).append(";'>");
        sb.append("This is an automated email, please do not reply.<br>");
        sb.append("&copy; ").append(esc(BRAND_NAME));
        sb.append("</div>");

        sb.append("</div></div>");
        return sb.toString();
    }

    // ================= REGISTRATION: OTP MAIL =================
    public static String otpEmail(String fullName, String otp, int validMinutes) {

        StringBuilder c = new StringBuilder();

        c.append("<p style='margin:0 0 12px 0;'>Hi ").append(esc(fullName)).append(",</p>");
        c.append("<p style='margin:0 0 12px 0;'>Your OTP to verify your email is: <b>")
         .append(esc(otp)).append("</b></p>");
        c.append("<p style='margin:0 0 12px 0;'>This OTP is valid for ").append(validMinutes)
         .append(" minutes. Please do not share it with anyone.</p>");
        c.append("<p style='margin:0;'>If you did not register, please ignore this email.</p>");

        return wrap("Email Verification OTP", c.toString());
    }

    // ================= REGISTRATION: SUCCESS MAIL =================
    public static String registrationSuccessEmail(String fullName, String loginId) {

        StringBuilder c = new StringBuilder();

        c.append("<p style='margin:0 0 12px 0;'>Hi ").append(esc(fullName)).append(",</p>");
        c.append("<p style='margin:0 0 12px 0;'>Your account has been created successfully. ")
         .append("You can now log in and start shopping.</p>");

        c.append(heading("Account Details"));
        c.append("<div style='border:1px solid ").append(GOLD)
         .append(";border-radius:6px;padding:12px 16px;background:").append(WHITE).append(";'>");
        c.append("<b>Name:</b> ").append(esc(fullName)).append("<br>");
        c.append("<b>Login ID:</b> ").append(esc(loginId));
        c.append("</div>");

        c.append("<p style='margin:24px 0 8px 0;text-align:center;color:").append(GOLD_DARK).append(";'>")
         .append("<b>Welcome to ").append(esc(BRAND_NAME)).append("!</b></p>");

        return wrap("Registration Successful", c.toString());
    }

    // ================= ORDER CONFIRMATION =================
    public static String orderConfirmation(OrderBean order, long orderId, List<OrderItemBean> items,
            double grandTotal) {

        StringBuilder c = new StringBuilder();

        c.append("<p style='margin:0 0 12px 0;'>Hi <b>").append(esc(order.getFullName())).append("</b>,</p>");
        c.append("<p style='margin:0 0 12px 0;'>Thank you for your order! It has been placed successfully, ")
         .append("and we are getting it ready to ship. Details are below.</p>");

        c.append(heading("Order Summary"));
        c.append("<div style='border:1px solid ").append(GOLD)
         .append(";border-radius:6px;padding:12px 16px;background:").append(WHITE).append(";'>");
        c.append("<b>Order ID:</b> #").append(orderId).append("<br>");
        c.append("<b>Payment Method:</b> ").append(esc(order.getPaymentMethod()));
        c.append("</div>");

        c.append(heading("Items"));
        c.append("<table width='100%' cellpadding='10' cellspacing='0' ")
         .append("style='border-collapse:collapse;border:1px solid ").append(LIGHT_GOLD).append(";'>");

        c.append("<tr style='background:").append(LIGHT_GOLD).append(";color:").append(TEXT_GOLD)
         .append(";text-align:left;'>")
         .append("<th style='padding:10px;'>Product</th>")
         .append("<th style='padding:10px;text-align:right;'>Price</th>")
         .append("<th style='padding:10px;text-align:center;'>Qty</th>")
         .append("<th style='padding:10px;text-align:right;'>Total</th>")
         .append("</tr>");

        for (OrderItemBean item : items) {
            c.append("<tr style='border-bottom:1px solid ").append(LIGHT_GOLD).append(";'>")
             .append("<td style='padding:10px;'>").append(esc(item.getProductName())).append("</td>")
             .append("<td style='padding:10px;text-align:right;'>").append(money(item.getPrice())).append("</td>")
             .append("<td style='padding:10px;text-align:center;'>").append(item.getQuantity()).append("</td>")
             .append("<td style='padding:10px;text-align:right;'>").append(money(item.getTotal())).append("</td>")
             .append("</tr>");
        }

        c.append("<tr style='background:").append(WHITE).append(";border-top:2px solid ").append(GOLD).append(";'>")
         .append("<td colspan='3' style='padding:12px 10px;text-align:right;color:").append(GOLD_DARK)
         .append(";'><b>Grand Total</b></td>")
         .append("<td style='padding:12px 10px;text-align:right;color:").append(GOLD_DARK)
         .append(";'><b>").append(money(grandTotal)).append("</b></td>")
         .append("</tr>");
        c.append("</table>");

        c.append(heading("Delivery Address"));
        c.append("<div style='border:1px solid ").append(GOLD)
         .append(";border-radius:6px;padding:12px 16px;background:").append(WHITE).append(";'>");
        c.append(esc(order.getFullName())).append("<br>")
         .append(esc(order.getAddress())).append("<br>")
         .append(esc(order.getCity())).append(" - ").append(esc(order.getPincode())).append("<br>")
         .append("Mobile: ").append(esc(order.getMobile()));
        c.append("</div>");

        c.append("<p style='margin:24px 0 8px 0;text-align:center;color:").append(GOLD_DARK).append(";'>")
         .append("<b>Thank you for shopping with ").append(esc(BRAND_NAME)).append("!</b></p>");

        return wrap("Order Confirmation", c.toString());
    }
}