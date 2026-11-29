<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>${isEdit ? 'Cập nhật danh mục' : 'Thêm danh mục mới'}</title>
</head>
<body>
  <div class="d-sm-flex align-items-center justify-content-between mb-4">
    <h1 class="h3 mb-0 text-gray-800">${isEdit ? 'Cập nhật danh mục' : 'Thêm danh mục mới'}</h1>
    <a class="btn btn-secondary btn-sm" href="<c:url value='/admin/categories/searchpaginated'/>">
      <i class="fas fa-arrow-left mr-1"></i> Quay lại danh sách
    </a>
  </div>

  <div class="card shadow mb-4" style="max-width: 640px;">
    <div class="card-body">
      <c:if test="${not empty alert}">
        <div class="alert alert-danger"><c:out value="${alert}"/></div>
      </c:if>

      <form action="<c:url value='/admin/categories/saveOrUpdate'/>" method="post" enctype="multipart/form-data">
        <c:if test="${category.id != null}">
          <input type="hidden" name="id" value="${category.id}"/>
        </c:if>

        <div class="form-group">
          <label class="font-weight-bold" for="name">Tên danh mục <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="name" name="name"
                 value="<c:out value='${category.name}'/>" maxlength="100" required/>
        </div>

        <div class="form-group">
          <label class="font-weight-bold" for="images">Link hình ảnh</label>
          <input type="text" class="form-control image-url-input" id="images" name="images"
                 data-preview="#cateImagePreview"
                 value="<c:out value='${category.images}'/>"
                 placeholder="https://... hoặc để trống nếu tải tệp lên"/>
        </div>

        <c:set var="hasExistingCateImg" value="${not empty category.images}"/>
        <c:if test="${hasExistingCateImg}">
          <c:choose>
            <c:when test="${fn:startsWith(category.images, 'http://') or fn:startsWith(category.images, 'https://')}">
              <c:set var="previewUrl" value="${category.images}"/>
            </c:when>
            <c:otherwise>
              <c:url value="/image" var="previewUrl">
                <c:param name="fname" value="${category.images}"/>
              </c:url>
            </c:otherwise>
          </c:choose>
        </c:if>

        <div class="form-group preview-box ${hasExistingCateImg ? '' : 'd-none'}">
          <label class="d-block small text-muted">Xem trước hình ảnh:</label>
          <img id="cateImagePreview" src="${hasExistingCateImg ? previewUrl : ''}" alt="<c:out value='${category.name}'/>"
               style="height: 110px; width: 180px; object-fit: cover; border: 1px solid #ddd; border-radius: 6px;"/>
        </div>

        <div class="form-group">
          <label class="font-weight-bold" for="imageFile">Upload hình ảnh (tùy chọn)</label>
          <div class="custom-file">
            <input type="file" class="custom-file-input" id="imageFile" name="imageFile"
                   accept="image/*" data-preview="#cateImagePreview"/>
            <label class="custom-file-label" for="imageFile">Chọn tệp hình ảnh...</label>
          </div>
        </div>

        <div class="form-group">
          <label class="font-weight-bold d-block">Trạng thái</label>
          <div class="custom-control custom-radio custom-control-inline">
            <input class="custom-control-input" type="radio" id="ston" name="status" value="1" ${category.status == 1 ? 'checked' : ''}/>
            <label class="custom-control-label cursor-pointer" for="ston">Hoạt động</label>
          </div>
          <div class="custom-control custom-radio custom-control-inline">
            <input class="custom-control-input" type="radio" id="stoff" name="status" value="0" ${category.status != 1 ? 'checked' : ''}/>
            <label class="custom-control-label cursor-pointer" for="stoff">Khóa</label>
          </div>
        </div>

        <button type="submit" class="btn btn-primary">
          <i class="fas fa-save mr-1"></i> ${isEdit ? 'Cập nhật' : 'Thêm mới'}
        </button>
        <a class="btn btn-light ml-2" href="<c:url value='/admin/categories/searchpaginated'/>">Hủy</a>
      </form>
    </div>
  </div>
</body>
</html>
