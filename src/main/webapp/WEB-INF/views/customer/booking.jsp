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
      <p class="text-sm text-slate-500">Chọn dịch vụ, thời gian và điều dưỡng phù hợp với nhu cầu của người cao tuổi.</p>
    </div>

    <form action="${pageContext.request.contextPath}/customer/booking" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
      <div class="grid sm:grid-cols-2 gap-5">
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Người được chăm sóc</label>
          <select name="recipientId" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
            <option value="">-- Chọn hồ sơ người cao tuổi --</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Gói dịch vụ chăm sóc</label>
          <select name="serviceId" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
            <option value="">-- Chọn dịch vụ --</option>
            <option value="1">Chăm sóc tại nhà cơ bản</option>
            <option value="2">Chăm sóc phục hồi chức năng</option>
            <option value="3">Đồng hành đi khám bệnh</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Ngày bắt đầu</label>
          <input type="date" name="bookingDate" required
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1.5">Khung giờ</label>
          <select name="timeSlot" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500">
            <option value="MORNING">Buổi sáng (07:30 - 11:30)</option>
            <option value="AFTERNOON">Buổi chiều (13:30 - 17:30)</option>
            <option value="FULLDAY">Cả ngày (07:30 - 17:30)</option>
          </select>
        </div>
      </div>

      <div>
        <label class="block text-sm font-semibold text-slate-700 mb-1.5">Ghi chú tình trạng sức khỏe &amp; yêu cầu thêm</label>
        <textarea name="notes" rows="3" placeholder="Ví dụ: Cần hỗ trợ đo huyết áp, nhắc uống thuốc sau ăn..."
                  class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500"></textarea>
      </div>

      <div class="flex items-center justify-end gap-3 pt-2">
        <a href="${pageContext.request.contextPath}/customer/appointments"
           class="px-4 py-2.5 rounded-xl text-sm font-semibold text-slate-600 bg-slate-100 hover:bg-slate-200 transition">
          Hủy
        </a>
        <button type="submit"
                class="px-5 py-2.5 rounded-xl text-sm font-semibold text-white bg-brand-600 hover:bg-brand-700 shadow-sm transition">
          Tìm điều dưỡng phù hợp
        </button>
      </div>
    </form>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
