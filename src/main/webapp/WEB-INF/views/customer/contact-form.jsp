<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- UC-06: form binding với EmergencyContactDTO; submit sẽ quay về Controller cùng URL. --%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-3xl w-full mx-auto px-4 py-8 space-y-6">
    <div>
      <a href="${pageContext.request.contextPath}/customer/contacts" class="text-sm font-semibold text-brand-700 hover:underline">
        <i class="fa-solid fa-arrow-left mr-1"></i>Quay lại danh bạ SOS
      </a>
      <h1 class="text-2xl font-extrabold text-slate-900 mt-3">
        <c:choose>
          <c:when test="${formAction == 'update'}">Sửa liên hệ SOS</c:when>
          <c:otherwise>Thêm liên hệ SOS</c:otherwise>
        </c:choose>
      </h1>
      <p class="text-sm text-slate-500 mt-1">Nhập thông tin người thân cần liên hệ khi có tình huống khẩn cấp.</p>
    </div>

    <c:if test="${not empty formError}">
      <div class="rounded-2xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700"><c:out value="${formError}" /></div>
    </c:if>

    <%-- formAction là create/update; Service sẽ kiểm tra dữ liệu và quyền trước khi DAO lưu. --%>
    <form action="${pageContext.request.contextPath}/customer/contacts" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-5">
      <input type="hidden" name="action" value="${formAction}" />
      <c:if test="${formAction == 'update'}">
        <input type="hidden" name="contactId" value="${contact.contactId}" />
      </c:if>

      <c:choose>
        <c:when test="${sessionScope.currentUser.role == 'FAMILY'}">
          <div>
            <label for="recipientId" class="block text-sm font-semibold text-slate-700 mb-1.5">Người được chăm sóc</label>
            <select id="recipientId" name="recipientId" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm">
              <option value="">-- Chọn hồ sơ --</option>
              <c:forEach var="recipient" items="${recipients}">
                <option value="${recipient.recipientId}" ${contact.recipientId == recipient.recipientId ? 'selected' : ''}>
                  <c:out value="${recipient.fullName}" />
                </option>
              </c:forEach>
            </select>
            <c:if test="${empty recipients}">
              <p class="text-xs text-amber-700 mt-1">Tài khoản chưa có hồ sơ người được chăm sóc.</p>
            </c:if>
          </div>
        </c:when>
        <c:otherwise>
          <c:if test="${not empty recipients}">
            <input type="hidden" name="recipientId" value="${recipients[0].recipientId}" />
            <p class="text-sm text-slate-600">Hồ sơ: <strong><c:out value="${recipients[0].fullName}" /></strong></p>
          </c:if>
          <c:if test="${empty recipients}">
            <div class="rounded-xl bg-amber-50 border border-amber-200 p-3 text-sm text-amber-800">
              Chưa có hồ sơ người được chăm sóc để gắn liên hệ SOS.
            </div>
          </c:if>
        </c:otherwise>
      </c:choose>

      <div>
        <label for="contactName" class="block text-sm font-semibold text-slate-700 mb-1.5">Tên người liên hệ <span class="text-rose-600">*</span></label>
        <input id="contactName" name="contactName" type="text" maxlength="100" required
               value="${fn:escapeXml(contact.contactName)}"
               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500" />
      </div>

      <div class="grid sm:grid-cols-2 gap-5">
        <div>
          <label for="phone" class="block text-sm font-semibold text-slate-700 mb-1.5">Số điện thoại <span class="text-rose-600">*</span></label>
          <input id="phone" name="phone" type="tel" maxlength="20" required pattern="0[0-9]{9,10}"
                 title="Số điện thoại Việt Nam gồm 10 hoặc 11 chữ số và bắt đầu bằng 0"
                 value="${fn:escapeXml(contact.phone)}"
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500" />
        </div>
        <div>
          <label for="relationship" class="block text-sm font-semibold text-slate-700 mb-1.5">Quan hệ</label>
          <input id="relationship" name="relationship" type="text" maxlength="50" placeholder="Ví dụ: Con gái"
                 value="${fn:escapeXml(contact.relationship)}"
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500" />
        </div>
      </div>

      <div class="grid sm:grid-cols-2 gap-5">
        <div>
          <label for="email" class="block text-sm font-semibold text-slate-700 mb-1.5">Email</label>
          <input id="email" name="email" type="email" maxlength="100"
                 value="${fn:escapeXml(contact.email)}"
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500" />
        </div>
        <div>
          <label for="priorityOrder" class="block text-sm font-semibold text-slate-700 mb-1.5">Thứ tự ưu tiên</label>
          <input id="priorityOrder" name="priorityOrder" type="number" min="1" max="99" required
                 value="${contact.priorityOrder > 0 ? contact.priorityOrder : 1}"
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500" />
          <p class="text-xs text-slate-500 mt-1">Số nhỏ hơn được liên hệ trước.</p>
        </div>
      </div>

      <div class="flex flex-wrap justify-end gap-3 pt-2">
        <a href="${pageContext.request.contextPath}/customer/contacts" class="px-4 py-2.5 rounded-xl border border-slate-300 text-slate-700 text-sm font-semibold hover:bg-slate-50">Hủy</a>
        <button type="submit" ${empty recipients ? 'disabled' : ''}
                class="px-5 py-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 disabled:opacity-50 text-white text-sm font-semibold">
          <c:choose>
            <c:when test="${formAction == 'update'}">Lưu thay đổi</c:when>
            <c:otherwise>Thêm liên hệ</c:otherwise>
          </c:choose>
        </button>
      </div>
    </form>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
