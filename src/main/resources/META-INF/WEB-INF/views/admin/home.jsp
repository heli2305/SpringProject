<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Dashboard Quản Trị</title>
</head>
<body>
  <div class="d-sm-flex align-items-center justify-content-between mb-4">
    <h1 class="h3 mb-0 text-gray-800">Dashboard Quản Trị</h1>
    <div>
      <a href="<c:url value='/admin/categories/searchpaginated'/>" class="btn btn-sm btn-primary shadow-sm mr-2">
        <i class="fas fa-folder fa-sm text-white-50 mr-1"></i> Quản lý Danh mục
      </a>
      <a href="<c:url value='/admin/users/searchpaginated'/>" class="btn btn-sm btn-success shadow-sm">
        <i class="fas fa-users fa-sm text-white-50 mr-1"></i> Quản lý Người dùng
      </a>
    </div>
  </div>

  <div class="row">
    <div class="col-xl-4 col-md-6 mb-4">
      <a href="<c:url value='/admin/categories/searchpaginated'/>" class="text-decoration-none">
        <div class="card border-left-primary shadow h-100 py-2">
          <div class="card-body">
            <div class="row no-gutters align-items-center">
              <div class="col mr-2">
                <div class="text-xs font-weight-bold text-primary text-uppercase mb-1">Tổng số danh mục</div>
                <div class="h5 mb-0 font-weight-bold text-gray-800">${totalCategories}</div>
              </div>
              <div class="col-auto">
                <i class="fas fa-folder fa-2x text-gray-300"></i>
              </div>
            </div>
          </div>
        </div>
      </a>
    </div>

    <div class="col-xl-4 col-md-6 mb-4">
      <a href="<c:url value='/admin/users/searchpaginated'/>" class="text-decoration-none">
        <div class="card border-left-success shadow h-100 py-2">
          <div class="card-body">
            <div class="row no-gutters align-items-center">
              <div class="col mr-2">
                <div class="text-xs font-weight-bold text-success text-uppercase mb-1">Tổng số tài khoản</div>
                <div class="h5 mb-0 font-weight-bold text-gray-800">${totalUsers}</div>
              </div>
              <div class="col-auto">
                <i class="fas fa-users fa-2x text-gray-300"></i>
              </div>
            </div>
          </div>
        </div>
      </a>
    </div>
  </div>

  <div class="card shadow mb-4">
    <div class="card-header py-3">
      <h6 class="m-0 font-weight-bold text-primary">Thông tin tài khoản đang đăng nhập</h6>
    </div>
    <div class="card-body">
      <p class="mb-2">Tài khoản: <strong><c:out value="${sessionScope.account.userName}"/></strong></p>
      <p class="mb-2">Họ tên: <strong><c:out value="${sessionScope.account.fullName}"/></strong></p>
      <p class="mb-2">Email: <strong><c:out value="${sessionScope.account.email}"/></strong></p>
      <p class="mb-0">Vai trò (roleid): <span class="badge badge-danger">${sessionScope.account.roleid} (Admin)</span></p>
    </div>
  </div>
</body>
</html>
