<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Đăng ký - SpringProject</title>
</head>
<body>
  <div class="card shadow-lg auth-card" style="max-width: 440px;">
    <div class="card-body p-4">
      <div class="text-center mb-3">
        <div class="text-primary mb-2">
          <i class="fas fa-user-plus fa-2x"></i>
        </div>
        <h4 class="font-weight-bold text-gray-900 mb-0">Tạo Tài Khoản</h4>
      </div>

      <c:if test="${not empty alert}">
        <div class="alert alert-danger small py-2 mb-3"><c:out value="${alert}"/></div>
      </c:if>

      <form action="${pageContext.request.contextPath}/register" method="post">
        <div class="form-row">
          <div class="form-group col-sm-6 mb-2">
            <label class="small font-weight-bold text-gray-700 mb-1" for="regUsername">Tài khoản <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="regUsername" name="username"
                   placeholder="Tên đăng nhập" value="<c:out value='${username}'/>" required>
          </div>
          <div class="form-group col-sm-6 mb-2">
            <label class="small font-weight-bold text-gray-700 mb-1" for="regFullname">Họ tên <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="regFullname" name="fullname"
                   placeholder="Họ và tên" value="<c:out value='${fullname}'/>" required>
          </div>
        </div>

        <div class="form-group mb-2">
          <label class="small font-weight-bold text-gray-700 mb-1" for="regEmail">Email <span class="text-danger">*</span></label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-envelope text-gray-400"></i></span>
            </div>
            <input type="email" class="form-control" id="regEmail" name="email"
                   placeholder="example@gmail.com" value="<c:out value='${email}'/>" required>
          </div>
        </div>

        <div class="form-group mb-2">
          <label class="small font-weight-bold text-gray-700 mb-1" for="regPhone">Số điện thoại</label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-phone text-gray-400"></i></span>
            </div>
            <input type="text" class="form-control" id="regPhone" name="phone"
                   placeholder="9-11 chữ số (tùy chọn)" value="<c:out value='${phone}'/>"
                   pattern="[0-9]{9,11}" title="Số điện thoại gồm 9-11 chữ số">
          </div>
        </div>

        <div class="form-group mb-2">
          <label class="small font-weight-bold text-gray-700 mb-1" for="regPassword">Mật khẩu <span class="text-danger">*</span></label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-lock text-gray-400"></i></span>
            </div>
            <input type="password" class="form-control" id="regPassword" name="password"
                   placeholder="Tối thiểu 6 ký tự" minlength="6" required>
            <div class="input-group-append">
              <button class="btn btn-outline-secondary toggle-password" type="button" data-target="#regPassword">
                <i class="fas fa-eye"></i>
              </button>
            </div>
          </div>
        </div>

        <div class="form-group mb-3">
          <label class="small font-weight-bold text-gray-700 mb-1" for="regRepassword">Nhập lại mật khẩu <span class="text-danger">*</span></label>
          <div class="input-group">
            <div class="input-group-prepend">
              <span class="input-group-text bg-white"><i class="fas fa-lock text-gray-400"></i></span>
            </div>
            <input type="password" class="form-control" id="regRepassword" name="repassword"
                   placeholder="Nhập lại mật khẩu" minlength="6" required>
            <div class="input-group-append">
              <button class="btn btn-outline-secondary toggle-password" type="button" data-target="#regRepassword">
                <i class="fas fa-eye"></i>
              </button>
            </div>
          </div>
        </div>

        <button type="submit" class="btn btn-primary btn-block font-weight-bold">
          <i class="fas fa-check-circle mr-1"></i> Tạo tài khoản
        </button>
      </form>

      <hr class="my-3">
      <div class="text-center small">
        Đã có tài khoản?
        <a class="font-weight-bold" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
      </div>
    </div>
  </div>
</body>
</html>
