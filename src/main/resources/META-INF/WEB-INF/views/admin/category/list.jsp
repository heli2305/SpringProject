<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Danh sách danh mục</title>
</head>
<body>
  <div class="d-sm-flex align-items-center justify-content-between mb-4">
    <div>
      <h1 class="h3 mb-0 text-gray-800">Quản lý danh mục</h1>
      <p class="text-muted small mb-0">Tìm kiếm và phân trang danh mục sản phẩm</p>
    </div>
    <a class="btn btn-primary btn-sm shadow-sm" href="<c:url value='/admin/categories/add'/>">
      <i class="fas fa-plus fa-sm text-white-50 mr-1"></i> Thêm danh mục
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

  <div class="card shadow mb-4">
    <div class="card-header py-3 d-flex flex-wrap justify-content-between align-items-center">
      <form class="form-inline my-1" action="<c:url value='/admin/categories/searchpaginated'/>" method="get">
        <input type="hidden" name="size" value="${categoryPage.size}"/>
        <div class="input-group">
          <input type="text" class="form-control form-control-sm" name="name" id="name"
                 value="<c:out value='${name}'/>" placeholder="Nhập từ khóa để tìm..." style="min-width: 220px;"/>
          <div class="input-group-append">
            <button class="btn btn-primary btn-sm" type="submit">
              <i class="fas fa-search fa-sm mr-1"></i>Tìm kiếm
            </button>
          </div>
        </div>
        <c:if test="${not empty name}">
          <a class="btn btn-outline-secondary btn-sm ml-2"
             href="<c:url value='/admin/categories/searchpaginated?size=${categoryPage.size}'/>">Xóa lọc</a>
        </c:if>
      </form>

      <form class="form-inline my-1" action="<c:url value='/admin/categories/searchpaginated'/>" method="get">
        <c:if test="${not empty name}">
          <input type="hidden" name="name" value="<c:out value='${name}'/>"/>
        </c:if>
        <label class="mr-2 small text-gray-700" for="size">Số dòng:</label>
        <select class="form-control form-control-sm" name="size" id="size" onchange="this.form.submit()">
          <option ${categoryPage.size == 3 ? 'selected' : ''} value="3">3</option>
          <option ${categoryPage.size == 5 ? 'selected' : ''} value="5">5</option>
          <option ${categoryPage.size == 10 ? 'selected' : ''} value="10">10</option>
          <option ${categoryPage.size == 15 ? 'selected' : ''} value="15">15</option>
          <option ${categoryPage.size == 20 ? 'selected' : ''} value="20">20</option>
        </select>
      </form>
    </div>

    <div class="card-body">
      <c:if test="${!categoryPage.hasContent()}">
        <div class="text-center py-4 text-muted">Không có danh mục nào</div>
      </c:if>

      <c:if test="${categoryPage.hasContent()}">
        <div class="table-responsive">
          <table class="table table-bordered table-hover mb-0">
            <thead class="thead-light">
              <tr>
                <th class="text-center" style="width: 65px;">STT</th>
                <th class="text-center" style="width: 140px;">Hình ảnh</th>
                <th>Tên danh mục</th>
                <th class="text-center" style="width: 130px;">Trạng thái</th>
                <th class="text-center" style="width: 145px;">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:set var="fallbackCateImg" value="https://placehold.co/110x60/eaecf4/858796?text=No+Image"/>
              <c:forEach items="${categoryPage.content}" var="cate" varStatus="STT">
                <tr>
                  <td class="text-center">${categoryPage.number * categoryPage.size + STT.index + 1}</td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${not empty cate.images and (fn:startsWith(cate.images, 'https://') or fn:startsWith(cate.images, 'http://'))}">
                        <img src="${cate.images}" alt="<c:out value='${cate.name}'/>"
                             onerror="this.onerror=null;this.src='${fallbackCateImg}';"
                             style="height: 54px; width: 100px; object-fit: cover; border-radius: 4px;"/>
                      </c:when>
                      <c:when test="${not empty cate.images}">
                        <c:url value="/image" var="imgUrl">
                          <c:param name="fname" value="${cate.images}"/>
                        </c:url>
                        <img src="${imgUrl}" alt="<c:out value='${cate.name}'/>"
                             onerror="this.onerror=null;this.src='${fallbackCateImg}';"
                             style="height: 54px; width: 100px; object-fit: cover; border-radius: 4px;"/>
                      </c:when>
                      <c:otherwise>
                        <span class="text-muted small">Không có ảnh</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="font-weight-bold text-gray-800"><c:out value="${cate.name}"/></td>
                  <td class="text-center">
                    <c:choose>
                      <c:when test="${cate.status == 1}">
                        <span class="badge badge-pill badge-success px-2 py-1">Hoạt động</span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge badge-pill badge-secondary px-2 py-1">Khóa</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-center">
                    <a class="btn btn-sm btn-outline-primary" title="Sửa"
                       href="<c:url value='/admin/categories/edit/${cate.id}'/>">
                      <i class="fas fa-edit"></i> Sửa
                    </a>
                    <c:url value="/admin/categories/delete/${cate.id}" var="deleteCateUrl"/>
                    <button type="button" class="btn btn-sm btn-outline-danger btn-confirm-delete"
                            data-delete-url="${deleteCateUrl}"
                            data-item-name="<c:out value='${cate.name}'/>">
                      <i class="fas fa-trash-alt"></i> Xóa
                    </button>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>

        <div class="d-flex flex-wrap justify-content-between align-items-center mt-3">
          <div class="small text-muted">
            Hiển thị trang <strong>${categoryPage.number + 1}</strong> / <strong>${categoryPage.totalPages}</strong>
            (Tổng <strong>${categoryPage.totalElements}</strong> danh mục)
          </div>

          <c:if test="${categoryPage.totalPages > 1}">
            <nav aria-label="Category pagination">
              <ul class="pagination pagination-sm mb-0">
                <li class="page-item ${categoryPage.first ? 'disabled' : ''}">
                  <c:url value="/admin/categories/searchpaginated" var="prevUrl">
                    <c:if test="${not empty name}"><c:param name="name" value="${name}"/></c:if>
                    <c:param name="size" value="${categoryPage.size}"/>
                    <c:param name="page" value="${categoryPage.number}"/>
                  </c:url>
                  <a class="page-link" href="${prevUrl}">&laquo; Trước</a>
                </li>

                <c:forEach items="${pageNumbers}" var="pageNumber">
                  <li class="${pageNumber == categoryPage.number + 1 ? 'page-item active' : 'page-item'}">
                    <c:url value="/admin/categories/searchpaginated" var="pageUrl">
                      <c:if test="${not empty name}"><c:param name="name" value="${name}"/></c:if>
                      <c:param name="size" value="${categoryPage.size}"/>
                      <c:param name="page" value="${pageNumber}"/>
                    </c:url>
                    <a class="page-link" href="${pageUrl}">${pageNumber}</a>
                  </li>
                </c:forEach>

                <li class="page-item ${categoryPage.last ? 'disabled' : ''}">
                  <c:url value="/admin/categories/searchpaginated" var="nextUrl">
                    <c:if test="${not empty name}"><c:param name="name" value="${name}"/></c:if>
                    <c:param name="size" value="${categoryPage.size}"/>
                    <c:param name="page" value="${categoryPage.number + 2}"/>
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
