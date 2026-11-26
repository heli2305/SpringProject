<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Trang chủ - SpringProject</title>
</head>
<body>
  <div class="container py-4">
    <c:if test="${not empty alert}">
      <div class="alert alert-danger alert-dismissible fade show" role="alert">
        <c:out value="${alert}"/>
        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
          <span aria-hidden="true">&times;</span>
        </button>
      </div>
    </c:if>
    <c:if test="${not empty success}">
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <c:out value="${success}"/>
        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
          <span aria-hidden="true">&times;</span>
        </button>
      </div>
    </c:if>

    <div class="card shadow-sm mb-4">
      <div class="card-body">
        <h4 class="font-weight-bold text-primary mb-2">Chào mừng đến với SpringProject</h4>
        <c:choose>
          <c:when test="${sessionScope.account != null}">
            <p class="mb-2 text-dark">
              Tài khoản: <strong><c:out value="${sessionScope.account.userName}"/></strong> |
              Họ tên: <strong><c:out value="${sessionScope.account.fullName}"/></strong> |
              Email: <strong><c:out value="${sessionScope.account.email}"/></strong>
            </p>
            <c:if test="${sessionScope.account.roleid == 1}">
              <a class="btn btn-primary btn-sm" href="<c:url value='/admin/categories/searchpaginated'/>">
                <i class="fas fa-folder mr-1"></i>Đi tới Quản lý Danh mục
              </a>
            </c:if>
          </c:when>
          <c:otherwise>
            <p class="mb-0 text-muted">
              Bạn chưa đăng nhập. Vui lòng
              <a href="<c:url value='/login'/>">đăng nhập</a> hoặc
              <a href="<c:url value='/register'/>">đăng ký tài khoản mới</a>.
            </p>
          </c:otherwise>
        </c:choose>
      </div>
    </div>

    <div class="card shadow-sm">
      <div class="card-header bg-white py-3">
        <h6 class="m-0 font-weight-bold text-primary">Danh mục hiện có</h6>
      </div>
      <div class="card-body">
        <c:choose>
          <c:when test="${empty categories}">
            <p class="text-muted mb-0">Chưa có danh mục nào.</p>
          </c:when>
          <c:otherwise>
            <div class="row">
              <c:forEach items="${categories}" var="cate">
                <c:if test="${cate.status == 1}">
                  <div class="col-md-4 col-lg-3 mb-3">
                    <div class="card h-100 border">
                      <c:if test="${not empty cate.images}">
                        <c:choose>
                          <c:when test="${fn:startsWith(cate.images, 'http://') or fn:startsWith(cate.images, 'https://')}">
                            <c:set var="imgSrc" value="${cate.images}"/>
                          </c:when>
                          <c:otherwise>
                            <c:url value="/image" var="imgSrc">
                              <c:param name="fname" value="${cate.images}"/>
                            </c:url>
                          </c:otherwise>
                        </c:choose>
                        <img src="${imgSrc}" class="card-img-top" style="height: 120px; object-fit: cover;"
                             alt="<c:out value='${cate.name}'/>">
                      </c:if>
                      <div class="card-body py-2 px-3">
                        <div class="font-weight-bold text-dark"><c:out value="${cate.name}"/></div>
                      </div>
                    </div>
                  </div>
                </c:if>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</body>
</html>
