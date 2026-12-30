<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%!
    // user ki value HTML me safe daalne ke liye
    String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
    String email = (String) session.getAttribute("otpEmail");

    // email ko mask karke dikhayenge, jaise su****@gmail.com
    String maskedEmail = "";
    if (email != null) {
        maskedEmail = email.replaceAll("(?<=.{2}).(?=[^@]*@)", "*");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Verify Email</title>
<style>
    body {
        margin: 0;
        background: #ffffff;
        color: #000000;
        font-family: Arial, Helvetica, sans-serif;
    }
    main {
        max-width: 360px;
        margin: 60px auto;
        padding: 0 16px;
    }
    h2 {
        margin: 0 0 12px 0;
        font-size: 20px;
    }
    p {
        margin: 0 0 16px 0;
        font-size: 14px;
        line-height: 1.5;
    }
    label {
        display: block;
        font-size: 14px;
        margin-bottom: 16px;
    }
    input[type="text"] {
        display: block;
        width: 100%;
        box-sizing: border-box;
        margin-top: 6px;
        padding: 8px;
        border: 1px solid #000000;
        font-size: 16px;
    }
    input[type="submit"] {
        padding: 8px 16px;
        margin-right: 8px;
        border: 1px solid #000000;
        background: #ffffff;
        color: #000000;
        font-size: 14px;
        cursor: pointer;
    }
    input[type="submit"]:hover {
        background: #000000;
        color: #ffffff;
    }
    .msg-error {
        color: #000000;
        font-weight: bold;
    }
    .msg-success {
        color: #000000;
    }
</style>
</head>
<body>

    <%@ include file="Header.jsp" %>

    <main>
        <h2>Verify your email</h2>
        <p>
            We have sent a 6-digit OTP to <b><%=esc(maskedEmail)%></b>.
            Enter it below to complete your registration.
        </p>

        <% if (error != null) { %>
            <p class="msg-error" role="alert"><%=esc(error)%></p>
        <% } %>
        <% if (success != null) { %>
            <p class="msg-success" role="status"><%=esc(success)%></p>
        <% } %>

        <form action="<%=request.getContextPath()%>/OtpVerifyCtl" method="post">
            <label>
                OTP
                <input type="text" name="otp" maxlength="6" pattern="[0-9]{6}" inputmode="numeric"
                       placeholder="6-digit OTP" required autocomplete="one-time-code">
            </label>
            <input type="submit" name="operation" value="Verify">
            <input type="submit" name="operation" value="Resend" formnovalidate>
        </form>
    </main>

    <%@ include file="Footer.jsp" %>
</body>
</html>