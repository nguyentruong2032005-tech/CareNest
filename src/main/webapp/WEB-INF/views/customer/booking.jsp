<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-5xl w-full mx-auto px-4 py-8 space-y-6">
    <div>
      <h1 class="text-2xl font-extrabold text-slate-900">Đặt lịch chăm sóc mới</h1>
      <p class="text-sm text-slate-500">Hệ thống sẽ tự động phân công điều dưỡng phù hợp với dịch vụ và thời gian bạn chọn.</p>
    </div>

    <c:if test="${not empty error}">
      <div class="rounded-2xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700 font-medium">
        <i class="fa-solid fa-circle-exclamation mr-1.5"></i> ${error}
      </div>
    </c:if>
    <c:if test="${param.cancelled == '1'}">
      <div class="rounded-2xl bg-amber-50 border border-amber-200 px-4 py-3 text-sm text-amber-800 font-medium">
        Đã hủy yêu cầu đặt lịch.
      </div>
    </c:if>
    <c:if test="${param.confirmed == '1' || param.payment == 'success'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800 font-medium">
        <i class="fa-solid fa-circle-check mr-1.5"></i> Đặt lịch thành công!
      </div>
    </c:if>
    <c:if test="${param.payment == 'failed'}">
      <div class="rounded-2xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700 font-medium">
        Thanh toán VNPAY thất bại. Vui lòng thử lại hoặc đổi sang trả sau.
      </div>
    </c:if>
    <c:if test="${param.reviewed == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800 font-medium">
        Cảm ơn bạn đã gửi đánh giá dịch vụ!
      </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/customer/booking" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
      <input type="hidden" name="action" value="create" />

      <div class="rounded-2xl bg-slate-50 border border-slate-200 p-4 grid sm:grid-cols-3 gap-4 text-sm">
        <div>
          <span class="text-slate-500 block">Người đặt</span>
          <span class="font-semibold text-slate-900">${currentUser.fullName}</span>
        </div>
        <div>
          <span class="text-slate-500 block">Số điện thoại</span>
          <span class="font-semibold text-slate-900">${currentUser.phone}</span>
        </div>
        <div>
          <span class="text-slate-500 block">Email</span>
          <span class="font-semibold text-slate-900">${currentUser.email}</span>
        </div>
      </div>

      <div class="grid sm:grid-cols-2 gap-5">
        <c:choose>
          <c:when test="${currentUser.role == 'FAMILY'}">
            <div>
              <label class="block text-sm font-semibold text-slate-700 mb-1.5">Người được chăm sóc</label>
              <select name="recipientId" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
                <option value="">-- Chọn hồ sơ người cao tuổi --</option>
                <c:forEach var="r" items="${recipients}">
                  <option value="${r.recipientId}">${r.fullName} - ${r.address}</option>
                </c:forEach>
              </select>
            </div>
          </c:when>
          <c:otherwise>
            <div>
              <label class="block text-sm font-semibold text-slate-700 mb-1.5">Địa chỉ chăm sóc</label>
              <input type="text" name="pickupAddress" required
                     value="${selfRecipient != null ? selfRecipient.address : ''}"
                     placeholder="Nhập địa chỉ chăm sóc..."
                     class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
            </div>
          </c:otherwise>
        </c:choose>

        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Danh mục</label>
          <select id="categoryFilter" onchange="filterServices()"
                  class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
            <option value="">-- Tất cả danh mục --</option>
            <c:forEach var="cat" items="${categories}">
              <option value="${cat}">${cat}</option>
            </c:forEach>
          </select>
        </div>

        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Gói dịch vụ chăm sóc</label>
          <select id="serviceSelect" name="serviceId" required
                  class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
            <option value="">-- Chọn dịch vụ --</option>
            <c:forEach var="s" items="${services}">
              <option value="${s.serviceId}" data-type="${s.serviceType}">
                ${s.serviceName} (${s.durationHours} giờ - ${s.basePrice} VNĐ)
              </option>
            </c:forEach>
          </select>
        </div>

        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Thời gian bắt đầu</label>
          <input type="datetime-local" name="startTime" required
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>
      </div>

      <div class="flex justify-end gap-3 pt-2">
        <a href="${pageContext.request.contextPath}/dashboard"
           class="px-5 py-2.5 rounded-xl border border-slate-300 text-slate-700 text-sm font-semibold hover:bg-slate-50 transition">
          Quay lại
        </a>
        <button type="submit"
                class="px-6 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition">
          <i class="fa-solid fa-wand-magic-sparkles mr-1.5"></i> Tìm Caregiver phù hợp
        </button>
      </div>
    </form>
  </main>

  <script>
    function filterServices() {
      const type = document.getElementById('categoryFilter').value;
      const options = document.querySelectorAll('#serviceSelect option[data-type]');
      options.forEach(opt => {
        opt.style.display = (!type || opt.dataset.type === type) ? '' : 'none';
      });
      document.getElementById('serviceSelect').value = '';
    }
  </script>
  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
