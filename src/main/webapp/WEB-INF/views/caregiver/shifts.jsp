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
      <h1 class="text-2xl font-extrabold text-slate-900">Quản lý Ca làm việc &amp; Báo cáo sau ca</h1>
      <p class="text-sm text-slate-500">Thực hiện dịch vụ, hoàn thành ca và nộp Post-Shift Status Report.</p>
    </div>

    <form action="${pageContext.request.contextPath}/caregiver/shift" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
      <h2 class="text-lg font-bold text-slate-900">Thao tác nhanh trên Ca làm việc</h2>
      <div class="grid sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Booking ID</label>
          <input type="number" name="bookingId" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div class="flex items-end gap-2">
          <button type="submit" name="action" value="start"
                  class="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold">
            Bắt đầu ca (Execute)
          </button>
          <button type="submit" name="action" value="complete"
                  class="px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold">
            Hoàn thành ca
          </button>
        </div>
      </div>
    </form>

    <form action="${pageContext.request.contextPath}/caregiver/shift" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
      <input type="hidden" name="action" value="submit_report" />
      <h2 class="text-lg font-bold text-slate-900">Nộp Post-Shift Status Report</h2>
      <div class="grid sm:grid-cols-5 gap-4">
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Booking ID</label>
          <input type="number" name="bookingId" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Huyết áp tâm thu</label>
          <input type="number" name="systolicBp" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Huyết áp tâm trương</label>
          <input type="number" name="diastolicBp" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Nhịp tim</label>
          <input type="number" name="heartRate" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Nhiệt độ (°C)</label>
          <input type="number" step="0.1" name="temperature" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
      </div>
      <div>
        <label class="block text-xs font-semibold text-slate-600 mb-1">Sự cố nhỏ (nếu có)</label>
        <input type="text" name="minorIncidents" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs font-semibold text-slate-600 mb-1">Tóm tắt tình trạng sức khỏe</label>
        <textarea name="healthSummary" rows="3" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"></textarea>
      </div>
      <div class="flex justify-end">
        <button type="submit" class="px-6 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold">
          Nộp báo cáo sau ca
        </button>
      </div>
    </form>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
