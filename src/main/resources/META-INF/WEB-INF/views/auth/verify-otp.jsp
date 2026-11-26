<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Kích hoạt tài khoản</title>
  <style>
    .box { width: 400px; margin: 64px auto; background: #fff; padding: 28px;
           border: 1px solid #ddd; border-radius: 6px; box-shadow: 0 2px 10px rgba(0,0,0,0.06); }
    .box h2 { text-align: center; color: #333; font-weight: 600; margin-bottom: 10px; }
    .hint { font-size: 13px; color: #666; text-align: center; margin-bottom: 14px; }
    .box input[type=text], .box input[type=email] {
      width: 100%; padding: 10px; margin: 7px 0; box-sizing: border-box;
      border: 1px solid #ccc; border-radius: 4px;
    }
    .box button { width: 100%; padding: 10px; background: #4e73df; color: #fff;
                  border: 0; border-radius: 4px; cursor: pointer; margin-top: 8px; font-weight: 600; }
    .box button.btn-secondary-otp { background: #6c757d; }
    .msg-alert { color: #a94442; background: #f2dede; padding: 10px; border-radius: 4px; margin-bottom: 10px; font-size: 14px; }
    .msg-success { color: #3c763d; background: #dff0d8; padding: 10px; border-radius: 4px; margin-bottom: 10px; font-size: 14px; }
  </style>
</head>
<body>
  <div class="box">
    <h2>Kích Hoạt Tài Khoản</h2>
    <p class="hint">Nhập mã OTP gồm 6 chữ số đã được gửi tới email của bạn (hiệu lực 5 phút).</p>

    <c:if test="${not empty alert}">
      <div class="msg-alert"><c:out value="${alert}"/></div>
    </c:if>
    <c:if test="${not empty success}">
      <div class="msg-success"><c:out value="${success}"/></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/verify-otp" method="post">
      <input type="email" name="email" placeholder="Email đăng ký" value="<c:out value='${email}'/>" required>
      <input type="text" name="otp" placeholder="Mã OTP (6 chữ số)" maxlength="6" autocomplete="one-time-code" required>
      <button type="submit">Xác thực tài khoản</button>
    </form>

    <form action="${pageContext.request.contextPath}/resend-otp" method="post">
      <input type="hidden" name="email" value="<c:out value='${email}'/>">
      <button type="submit" class="btn-secondary-otp">Gửi lại mã OTP</button>
    </form>

    <p style="text-align: center; font-size: 14px; margin-top: 16px;">
      <a href="${pageContext.request.contextPath}/login">Quay lại đăng nhập</a>
    </p>
  </div>
</body>
</html>
