<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-3xl w-full mx-auto px-4 py-8 space-y-6">
    <div>
      <h1 class="text-2xl font-extrabold text-slate-900">Báo cáo sau ca &amp; Đánh giá dịch vụ</h1>
      <p class="text-sm text-slate-500">Mã đặt lịch: <strong>${booking.bookingCode}</strong></p>
    </div>

    <c:if test="${not empty report}">
      <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-3">
        <h2 class="text-lg font-bold text-slate-900">Báo cáo tình trạng sau ca (Post-Shift Status Report)</h2>
        <div class="grid sm:grid-cols-4 gap-3 text-sm bg-slate-50 p-4 rounded-2xl">
          <div><span class="text-slate-500 block">Huyết áp</span><strong>${report.systolicBp}/${report.diastolicBp} mmHg</strong></div>
          <div><span class="text-slate-500 block">Nhịp tim</span><strong>${report.heartRate} bpm</strong></div>
          <div><span class="text-slate-500 block">Nhiệt độ</span><strong>${report.temperature} °C</strong></div>
          <div><span class="text-slate-500 block">Bất thường</span><strong>${report.abnormalTrend ? 'Có' : 'Không'}</strong></div>
        </div>
        <p class="text-sm text-slate-700"><strong>Sự cố nhỏ:</strong> ${report.minorIncidents}</p>
        <p class="text-sm text-slate-700"><strong>Tóm tắt sức khỏe:</strong> ${report.healthSummary}</p>
      </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/customer/review" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
      <input type="hidden" name="bookingId" value="${booking.bookingId}" />
      <h2 class="text-lg font-bold text-slate-900">Đánh giá Caregiver</h2>
      <div>
        <label class="block text-sm font-semibold text-slate-700 mb-1">Số sao (1 - 5)</label>
        <select name="rating" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm">
          <option value="5">5 sao - Rất hài lòng</option>
          <option value="4">4 sao - Hài lòng</option>
          <option value="3">3 sao - Bình thường</option>
          <option value="2">2 sao - Chưa tốt</option>
          <option value="1">1 sao - Không hài lòng</option>
        </select>
      </div>
      <div>
        <label class="block text-sm font-semibold text-slate-700 mb-1">Nhận xét</label>
        <textarea name="comment" rows="3" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm"
                  placeholder="Chia sẻ trải nghiệm của bạn về dịch vụ..."></textarea>
      </div>
      <div class="flex justify-end">
        <button type="submit" class="px-6 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold">
          Gửi đánh giá
        </button>
      </div>
    </form>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
