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

    <div class="card border-0 shadow-sm mb-4 bg-white">
      <div class="card-body d-flex flex-wrap justify-content-between align-items-center p-4">
        <div>
          <h4 class="font-weight-bold text-primary mb-1">Chào mừng đến với SpringProject</h4>
          <c:choose>
            <c:when test="${sessionScope.account != null}">
              <p class="mb-0 text-muted small">
                Xin chào <strong><c:out value="${not empty sessionScope.account.fullName ? sessionScope.account.fullName : sessionScope.account.userName}"/></strong>
                (<c:out value="${sessionScope.account.email}"/>)
              </p>
            </c:when>
            <c:otherwise>
              <p class="mb-0 text-muted small">Đăng nhập hoặc tạo tài khoản mới để sử dụng đầy đủ chức năng.</p>
            </c:otherwise>
          </c:choose>
        </div>
        <div class="mt-3 mt-md-0">
          <c:choose>
            <c:when test="${sessionScope.account == null}">
              <a class="btn btn-primary btn-sm mr-2" href="<c:url value='/login'/>">
                <i class="fas fa-sign-in-alt mr-1"></i>Đăng nhập
              </a>
              <a class="btn btn-outline-primary btn-sm" href="<c:url value='/register'/>">Đăng ký</a>
            </c:when>
            <c:when test="${sessionScope.account.roleid == 1}">
              <a class="btn btn-primary btn-sm" href="<c:url value='/admin/home'/>">
                <i class="fas fa-user-shield mr-1"></i>Vào trang Quản trị
              </a>
            </c:when>
          </c:choose>
        </div>
      </div>
    </div>

    <div class="card border-0 shadow-sm">
      <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <h6 class="m-0 font-weight-bold text-primary">
          <i class="fas fa-th-large mr-1"></i>Danh mục hiện có
        </h6>
      </div>
      <div class="card-body">
        <c:choose>
          <c:when test="${empty categories}">
            <div class="text-center py-4 text-muted">Chưa có danh mục nào.</div>
          </c:when>
          <c:otherwise>
            <div class="row">
              <c:forEach items="${categories}" var="cate">
                <c:if test="${cate.status == 1}">
                  <div class="col-6 col-md-4 col-lg-3 mb-3">
                    <div class="card h-100 border category-card shadow-sm">
                      <c:set var="fallbackImg" value="https://placehold.co/200x120/4e73df/ffffff?text=Category"/>
                      <c:choose>
                        <c:when test="${not empty cate.images and (fn:startsWith(cate.images, 'http://') or fn:startsWith(cate.images, 'https://'))}">
                          <c:set var="imgSrc" value="${cate.images}"/>
                        </c:when>
                        <c:when test="${not empty cate.images}">
                          <c:url value="/image" var="imgSrc">
                            <c:param name="fname" value="${cate.images}"/>
                          </c:url>
                        </c:when>
                        <c:otherwise>
                          <c:set var="imgSrc" value="${fallbackImg}"/>
                        </c:otherwise>
                      </c:choose>
                      <img src="${imgSrc}" class="card-img-top category-thumb"
                           onerror="this.onerror=null;this.src='${fallbackImg}';"
                           alt="<c:out value='${cate.name}'/>">
                      <div class="card-body py-2 px-3 d-flex align-items-center">
                        <div class="font-weight-bold text-gray-800 text-truncate" title="<c:out value='${cate.name}'/>">
                          <c:out value="${cate.name}"/>
                        </div>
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
