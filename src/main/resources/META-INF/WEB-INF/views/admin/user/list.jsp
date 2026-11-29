<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Danh sách người dùng</title>
</head>
<body>
  <div class="d-sm-flex align-items-center justify-content-between mb-4">
    <div>
      <h1 class="h3 mb-0 text-gray-800">Quản lý người dùng</h1>
      <p class="text-muted small mb-0">Tìm kiếm, phân trang và quản lý tài khoản hệ thống</p>
    </div>
    <a class="btn btn-primary btn-sm shadow-sm" href="<c:url value='/admin/users/add'/>">
      <i class="fas fa-user-plus fa-sm text-white-50 mr-1"></i> Thêm người dùng
    </a>
  </div>

  <c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show" role="alert">
      <c:out value="${message}"/>
      <button type="button" class="close" data-dismiss="alert" aria-label="Close">
        <span aria-hidden="true">&times;</span>
      </button>
    </div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
      <c:out value="${error}"/>
      <button type="button" class="close" data-dismiss="alert" aria-label="Close">
        <span aria-hidden="true">&times;</span>
      </button>
    </div>
  </c:if>

  <div class="card shadow mb-4">
    <div class="card-header py-3 d-flex flex-wrap justify-content-between align-items-center">
      <form class="form-inline my-1" action="<c:url value='/admin/users/searchpaginated'/>" method="get">
        <input type="hidden" name="size" value="${userPage.size}"/>
        <div class="input-group">
          <input type="text" class="form-control form-control-sm" name="keyword" id="keyword"
                 value="<c:out value='${keyword}'/>" placeholder="Tìm tài khoản, họ tên, email, SĐT..." style="min-width: 240px;"/>
          <div class="input-group-append">
            <button class="btn btn-primary btn-sm" type="submit">
              <i class="fas fa-search fa-sm mr-1"></i>Tìm kiếm
            </button>
          </div>
        </div>
        <c:if test="${not empty keyword}">
          <a class="btn btn-outline-secondary btn-sm ml-2"
             href="<c:url value='/admin/users/searchpaginated?size=${userPage.size}'/>">Xóa lọc</a>
        </c:if>
      </form>

      <form class="form-inline my-1" action="<c:url value='/admin/users/searchpaginated'/>" method="get">
        <c:if test="${not empty keyword}">
          <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>"/>
        </c:if>
        <label class="mr-2 small text-gray-700" for="size">Số dòng:</label>
        <select class="form-control form-control-sm" name="size" id="size" onchange="this.form.submit()">
          <option ${userPage.size == 3 ? 'selected' : ''} value="3">3</option>
          <option ${userPage.size == 5 ? 'selected' : ''} value="5">5</option>
          <option ${userPage.size == 10 ? 'selected' : ''} value="10">10</option>
          <option ${userPage.size == 15 ? 'selected' : ''} value="15">15</option>
          <option ${userPage.size == 20 ? 'selected' : ''} value="20">20</option>
        </select>
      </form>
    </div>

    <div class="card-body">
      <c:if test="${!userPage.hasContent()}">
        <div class="text-center py-4 text-muted">Không có người dùng nào</div>
      </c:if>

      <c:if test="${userPage.hasContent()}">
        <div class="table-responsive">
          <table class="table table-bordered table-hover mb-0">
            <thead class="thead-light">
              <tr>
                <th class="text-center" style="width: 60px;">STT</th>
                <th class="text-center" style="width: 70px;">Ảnh</th>
                <th>Tài khoản</th>
                <th>Họ tên</th>
                <th>Email</th>
                <th style="width: 120px;">SĐT</th>
                <th class="text-center" style="width: 105px;">Vai trò</th>
                <th class="text-center" style="width: 115px;">Trạng thái</th>
                <th class="text-center" style="width: 145px;">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:set var="defaultAvatar" value="${pageContext.request.contextPath}/static/templates/sb-admin-2/img/undraw_profile.svg"/>
              <c:forEach items="${userPage.content}" var="u" varStatus="STT">
                <tr>
                  <td class="text-center">${userPage.number * userPage.size + STT.index + 1}</td>
                  <td class="text-center">
                    <c:set var="userAvatarUrl" value="${defaultAvatar}"/>
                    <c:if test="${not empty u.avatar and u.avatar ne 'avata.png' and u.avatar ne 'avatar.png'}">
                      <c:choose>
                        <c:when test="${fn:startsWith(u.avatar, 'http://') or fn:startsWith(u.avatar, 'https://')}">
                          <c:set var="userAvatarUrl" value="${u.avatar}"/>
                        </c:when>
                        <c:otherwise>
                          <c:url value="/image" var="userAvatarUrl">
                            <c:param name="fname" value="${u.avatar}"/>
                          </c:url>
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                    <img src="${userAvatarUrl}" alt="Avatar" class="rounded-circle border"
                         onerror="this.onerror=null;this.src='${defaultAvatar}';"
                         style="width: 38px; height: 38px; object-fit: cover;"/>
                  </td>
                  <td class="font-weight-bold text-gray-800"><c:out value="${u.userName}"/></td>
                  <td><c:out value="${u.fullName}"/></td>
                  <td><c:out value="${u.email}"/></td>
                  <td><c:out value="${not empty u.phone ? u.phone : '-'}"/></td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${u.roleid == 1}">
                        <span class="badge badge-pill badge-danger px-2 py-1">Admin</span>
                      </c:when>
                      <c:when test="${u.roleid == 2}">
                        <span class="badge badge-pill badge-warning px-2 py-1">Manager</span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge badge-pill badge-info px-2 py-1">User</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${u.status == 1}">
                        <span class="badge badge-pill badge-success px-2 py-1">Hoạt động</span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge badge-pill badge-secondary px-2 py-1">Khóa</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <a class="btn btn-sm btn-outline-primary" title="Sửa"
                       href="<c:url value='/admin/users/edit/${u.id}'/>">
                      <i class="fas fa-edit"></i> Sửa
                    </a>
                    <c:choose>
                      <c:when test="${sessionScope.account != null and sessionScope.account.id == u.id}">
                        <button type="button" class="btn btn-sm btn-outline-secondary" disabled
                                title="Không thể xóa tài khoản đang đăng nhập">
                          <i class="fas fa-trash-alt"></i> Xóa
                        </button>
                      </c:when>
                      <c:otherwise>
                        <c:url value="/admin/users/delete/${u.id}" var="deleteUserUrl"/>
                        <button type="button" class="btn btn-sm btn-outline-danger btn-confirm-delete"
                                data-delete-url="${deleteUserUrl}"
                                data-item-name="<c:out value='${u.userName}'/>">
                          <i class="fas fa-trash-alt"></i> Xóa
                        </button>
                      </c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>

        <div class="d-flex flex-wrap justify-content-between align-items-center mt-3">
          <div class="small text-muted">
            Hiển thị trang <strong>${userPage.number + 1}</strong> / <strong>${userPage.totalPages}</strong>
            (Tổng <strong>${userPage.totalElements}</strong> người dùng)
          </div>

          <c:if test="${userPage.totalPages > 1}">
            <nav aria-label="User pagination">
              <ul class="pagination pagination-sm mb-0">
                <li class="page-item ${userPage.first ? 'disabled' : ''}">
                  <c:url value="/admin/users/searchpaginated" var="prevUrl">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    <c:param name="size" value="${userPage.size}"/>
                    <c:param name="page" value="${userPage.number}"/>
                  </c:url>
                  <a class="page-link" href="${prevUrl}">&laquo; Trước</a>
                </li>

                <c:forEach items="${pageNumbers}" var="pageNumber">
                  <li class="${pageNumber == userPage.number + 1 ? 'page-item active' : 'page-item'}">
                    <c:url value="/admin/users/searchpaginated" var="pageUrl">
                      <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                      <c:param name="size" value="${userPage.size}"/>
                      <c:param name="page" value="${pageNumber}"/>
                    </c:url>
                    <a class="page-link" href="${pageUrl}">${pageNumber}</a>
                  </li>
                </c:forEach>

                <li class="page-item ${userPage.last ? 'disabled' : ''}">
                  <c:url value="/admin/users/searchpaginated" var="nextUrl">
                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    <c:param name="size" value="${userPage.size}"/>
                    <c:param name="page" value="${userPage.number + 2}"/>
                  </c:url>
                  <a class="page-link" href="${nextUrl}">Sau &raquo;</a>
                </li>
              </ul>
            </nav>
          </c:if>
        </div>
      </c:if>
    </div>
  </div>
</body>
</html>
