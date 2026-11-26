<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đăng ký</title>
  <style>
    .box { width: 400px; margin: 54px auto; background: #fff; padding: 28px;
           border: 1px solid #ddd; border-radius: 6px; box-shadow: 0 2px 10px rgba(0,0,0,0.06); }
    .box h2 { text-align: center; color: #333; font-weight: 600; }
    .box input[type=text], .box input[type=email], .box input[type=password] {
      width: 100%; padding: 10px; margin: 7px 0; box-sizing: border-box;
      border: 1px solid #ccc; border-radius: 4px;
    }
    .box button { width: 100%; padding: 10px; background: #4e73df; color: #fff;
                  border: 0; border-radius: 4px; cursor: pointer; margin-top: 8px; font-weight: 600; }
    .box button:hover { background: #2e59d9; }
    .msg-alert { color: #a94442; background: #f2dede; padding: 10px; border-radius: 4px; margin-bottom: 10px; font-size: 14px; }
  </style>
</head>
<body>
  <div class="box">
    <h2>Tạo Tài Khoản Mới</h2>

    <c:if test="${not empty alert}">
      <div class="msg-alert"><c:out value="${alert}"/></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="post">
      <input type="text" name="username" placeholder="Tài khoản" value="<c:out value='${username}'/>" required>
      <input type="text" name="fullname" placeholder="Họ tên" value="<c:out value='${fullname}'/>" required>
      <input type="email" name="email" placeholder="Nhập Email" value="<c:out value='${email}'/>" required>
      <input type="text" name="phone" placeholder="Số điện thoại (9-11 số)" value="<c:out value='${phone}'/>"
             pattern="[0-9]{9,11}" title="Số điện thoại gồm 9-11 chữ số">
      <input type="password" name="password" placeholder="Mật khẩu (tối thiểu 6 ký tự)" minlength="6" required>
      <input type="password" name="repassword" placeholder="Nhập lại mật khẩu" minlength="6" required>
      <button type="submit">Tạo tài khoản</button>
    </form>

    <p style="text-align: center; font-size: 14px;">
      Đã có tài khoản?
      <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
    </p>
  </div>
</body>
</html>
