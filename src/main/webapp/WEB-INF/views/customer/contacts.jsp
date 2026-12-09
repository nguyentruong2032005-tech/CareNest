<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- UC-06: hiển thị danh sách EmergencyContactDTO do EmergencyContactController cung cấp. --%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-5xl w-full mx-auto px-4 py-8 space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Danh bạ khẩn cấp SOS</h1>
        <p class="text-sm text-slate-500">Quản lý những người cần liên hệ khi người thân cần hỗ trợ khẩn cấp.</p>
      </div>
      <%-- Mở form tạo liên hệ; Controller nhờ Service lấy các hồ sơ được phép gắn liên hệ. --%>
      <a href="${pageContext.request.contextPath}/customer/contacts?action=new"
         class="px-4 py-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-sm font-semibold shadow-sm transition inline-flex items-center gap-2">
        <i class="fa-solid fa-user-plus"></i> Thêm liên hệ SOS
      </a>
    </div>

    <c:if test="${param.saved == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800">Đã thêm liên hệ SOS.</div>
    </c:if>
    <c:if test="${param.updated == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800">Đã cập nhật liên hệ SOS.</div>
    </c:if>
    <c:if test="${param.deleted == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800">Đã xóa liên hệ SOS.</div>
    </c:if>
    <c:if test="${not empty param.error}">
      <div class="rounded-2xl bg-amber-50 border border-amber-200 px-4 py-3 text-sm text-amber-800">
        Không tìm thấy liên hệ hoặc dữ liệu gửi lên không hợp lệ.
      </div>
    </c:if>

    <section class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm">
      <c:choose>
        <c:when test="${empty contacts}">
          <div class="text-center py-10 text-slate-500">
            <div class="w-14 h-14 rounded-2xl bg-rose-50 text-rose-500 flex items-center justify-center mx-auto mb-3">
              <i class="fa-solid fa-phone-volume text-xl"></i>
            </div>
            <p class="font-semibold text-slate-700">Chưa có liên hệ khẩn cấp</p>
            <p class="text-sm mt-1">Thêm số điện thoại người thân để tiện liên hệ khi cần.</p>
          </div>
        </c:when>
        <c:otherwise>
          <div class="space-y-4">
            <%-- Mỗi dòng là một DTO liên hệ, kèm các thao tác sửa và xóa. --%>
            <c:forEach var="contact" items="${contacts}">
              <article class="rounded-2xl border border-slate-200 p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div class="space-y-1.5">
                  <div class="flex flex-wrap items-center gap-2">
                    <h2 class="font-bold text-slate-900"><c:out value="${contact.contactName}" /></h2>
                    <c:if test="${not empty contact.relationship}">
                      <span class="text-xs rounded-full bg-slate-100 px-2.5 py-1 text-slate-600"><c:out value="${contact.relationship}" /></span>
                    </c:if>
                    <span class="text-xs rounded-full bg-rose-50 px-2.5 py-1 text-rose-700">Ưu tiên ${contact.priorityOrder}</span>
                  </div>
                  <p class="text-sm text-slate-500">Hồ sơ: <c:out value="${contact.recipientName}" /></p>
                  <a class="text-sm font-semibold text-brand-700 hover:underline" href="tel:${fn:escapeXml(contact.phone)}">
                    <i class="fa-solid fa-phone mr-1"></i><c:out value="${contact.phone}" />
                  </a>
                  <c:if test="${not empty contact.email}">
                    <p class="text-sm text-slate-500"><i class="fa-regular fa-envelope mr-1"></i><c:out value="${contact.email}" /></p>
                  </c:if>
                </div>
                <div class="flex items-center gap-2">
                  <a href="${pageContext.request.contextPath}/customer/contacts?action=edit&amp;id=${contact.contactId}"
                     class="px-3.5 py-2 rounded-xl border border-slate-300 text-slate-700 hover:bg-slate-50 text-sm font-semibold">
                    <i class="fa-solid fa-pen mr-1"></i>Sửa
                  </a>
                  <form action="${pageContext.request.contextPath}/customer/contacts" method="POST"
                        onsubmit="return confirm('Bạn có chắc muốn xóa liên hệ này?');">
                    <input type="hidden" name="action" value="delete" />
                    <input type="hidden" name="contactId" value="${contact.contactId}" />
                    <button type="submit" class="px-3.5 py-2 rounded-xl border border-rose-200 text-rose-700 hover:bg-rose-50 text-sm font-semibold">
                      <i class="fa-solid fa-trash mr-1"></i>Xóa
                    </button>
                  </form>
                </div>
              </article>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
