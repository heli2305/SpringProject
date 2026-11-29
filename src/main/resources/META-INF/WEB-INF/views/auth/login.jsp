<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đăng nhập - SpringProject</title>
</head>
<body>
  <div class="card shadow-lg auth-card">
    <div class="card-body p-4 p-sm-5">
      <div class="text-center mb-4">
        <div class="text-primary mb-2">
          <i class="fas fa-layer-group fa-2x"></i>
        </div>
        <h4 class="font-weight-bold text-gray-900 mb-1">Đăng Nhập</h4>
        <p class="small text-muted mb-0">Đăng nhập vào hệ thống SpringProject</p>
      </div>

      <c:if test="${not empty success}">
        <div class="alert alert-success small py-2"><c:out value="${success}"/></div>
      </c:if>
      <c:if test="${not empty alert}">
        <div class="alert alert-danger small py-2">
          <c:out value="${alert}"/>
          <c:if test="${needVerify}">
            <div class="mt-1">
              <a class="font-weight-bold text-danger" href="${pageContext.request.contextPath}/verify-otp">Xác thực OTP ngay &rarr;</a>
            </div>
          </c:if>
        </div>
      </c:if>

      <form action="${pageContext.request.contextPath}/login" method="post">
        <div class="form-group">
          <label class="small font-weight-bold text-gray-700" for="loginUsername">Tài khoản</label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-user text-gray-400"></i></span>
            </div>
            <input type="text" class="form-control" id="loginUsername" name="username"
                   placeholder="Nhập tài khoản" value="<c:out value='${username}'/>" required autofocus>
          </div>
        </div>

        <div class="form-group">
          <label class="small font-weight-bold text-gray-700" for="loginPassword">Mật khẩu</label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-lock text-gray-400"></i></span>
            </div>
            <input type="password" class="form-control" id="loginPassword" name="password"
                   placeholder="Nhập mật khẩu" required>
            <div class="input-group-append">
              <button class="btn btn-outline-secondary toggle-password" type="button" data-target="#loginPassword" title="Hiện/ẩn mật khẩu">
                <i class="fas fa-eye"></i>
              </button>
            </div>
          </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-3 small">
          <div class="custom-control custom-checkbox">
            <input type="checkbox" class="custom-control-input" id="rememberMe" name="remember">
            <label class="custom-control-label text-gray-700 cursor-pointer" for="rememberMe">Nhớ tôi</label>
          </div>
          <a href="${pageContext.request.contextPath}/">Về trang chủ</a>
        </div>

        <button type="submit" class="btn btn-primary btn-block font-weight-bold">
          <i class="fas fa-sign-in-alt mr-1"></i> Đăng nhập
        </button>
      </form>

      <hr class="my-4">
      <div class="text-center small">
        Chưa có tài khoản?
        <a class="font-weight-bold" href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
      </div>
    </div>
  </div>
</body>
</html>
