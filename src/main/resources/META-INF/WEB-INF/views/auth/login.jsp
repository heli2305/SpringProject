<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đăng nhập</title>
  <style>
    .box { width: 380px; margin: 72px auto; background: #fff; padding: 28px;
           border: 1px solid #ddd; border-radius: 6px; box-shadow: 0 2px 10px rgba(0,0,0,0.06); }
    .box h2 { text-align: center; color: #333; font-weight: 600; }
    .box input[type=text], .box input[type=password] {
      width: 100%; padding: 10px; margin: 8px 0; box-sizing: border-box;
      border: 1px solid #ccc; border-radius: 4px;
    }
    .box button { width: 100%; padding: 10px; background: #4e73df; color: #fff;
                  border: 0; border-radius: 4px; cursor: pointer; font-weight: 600; }
    .box button:hover { background: #2e59d9; }
    .msg-alert { color: #a94442; background: #f2dede; padding: 10px; border-radius: 4px; margin-bottom: 10px; font-size: 14px; }
    .msg-success { color: #3c763d; background: #dff0d8; padding: 10px; border-radius: 4px; margin-bottom: 10px; font-size: 14px; }
    .remember { font-size: 14px; color: #666; margin: 6px 0 12px; display: flex; justify-content: space-between; align-items: center; }
  </style>
</head>
<body>
  <div class="box">
    <h2>Đăng Nhập Vào Hệ Thống</h2>

    <c:if test="${not empty success}">
      <div class="msg-success"><c:out value="${success}"/></div>
    </c:if>
    <c:if test="${not empty alert}">
      <div class="msg-alert">
        <c:out value="${alert}"/>
        <c:if test="${needVerify}">
          <div style="margin-top: 6px;">
            <a href="${pageContext.request.contextPath}/verify-otp">Xác thực OTP ngay</a>
          </div>
        </c:if>
      </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="post">
      <input type="text" name="username" placeholder="Tài khoản" value="<c:out value='${username}'/>" required>
      <input type="password" name="password" placeholder="Mật khẩu" required>
      <div class="remember">
        <label class="mb-0"><input type="checkbox" name="remember"> Nhớ tôi</label>
        <a href="${pageContext.request.contextPath}/">Trang chủ</a>
      </div>
      <button type="submit">Đăng nhập</button>
    </form>

    <p style="text-align: center; font-size: 14px;">
      Chưa có tài khoản?
      <a href="${pageContext.request.contextPath}/register">Đăng ký</a>
    </p>
  </div>
</body>
</html>
