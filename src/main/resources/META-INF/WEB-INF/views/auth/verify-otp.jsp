<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Kích hoạt tài khoản - SpringProject</title>
</head>
<body>
  <div class="card shadow-lg auth-card">
    <div class="card-body p-4 p-sm-5">
      <div class="text-center mb-4">
        <div class="text-primary mb-2">
          <i class="fas fa-shield-alt fa-2x"></i>
        </div>
        <h4 class="font-weight-bold text-gray-900 mb-1">Kích Hoạt Tài Khoản</h4>
        <p class="small text-muted mb-0">Nhập mã OTP 6 chữ số đã gửi tới email (hiệu lực 5 phút)</p>
      </div>

      <c:if test="${not empty alert}">
        <div class="alert alert-danger small py-2"><c:out value="${alert}"/></div>
      </c:if>
      <c:if test="${not empty success}">
        <div class="alert alert-success small py-2"><c:out value="${success}"/></div>
      </c:if>

      <form action="${pageContext.request.contextPath}/verify-otp" method="post">
        <div class="form-group">
          <label class="small font-weight-bold text-gray-700" for="otpEmail">Email đăng ký</label>
          <input type="email" class="form-control" id="otpEmail" name="email"
                 placeholder="Email đã đăng ký" value="<c:out value='${email}'/>" required>
        </div>

        <div class="form-group">
          <label class="small font-weight-bold text-gray-700" for="otpCode">Mã OTP</label>
          <input type="text" class="form-control otp-input" id="otpCode" name="otp"
                 placeholder="------" maxlength="6" autocomplete="one-time-code" required autofocus>
        </div>

        <button type="submit" class="btn btn-primary btn-block font-weight-bold">
          <i class="fas fa-check mr-1"></i> Xác thực tài khoản
        </button>
      </form>

      <form action="${pageContext.request.contextPath}/resend-otp" method="post" class="mt-2">
        <input type="hidden" name="email" value="<c:out value='${email}'/>">
        <button type="submit" class="btn btn-outline-secondary btn-block btn-sm">
          <i class="fas fa-redo mr-1"></i> Gửi lại mã OTP
        </button>
      </form>

      <hr class="my-4">
      <div class="text-center small">
        <a href="${pageContext.request.contextPath}/login">&larr; Quay lại đăng nhập</a>
      </div>
    </div>
  </div>
</body>
</html>
