<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-7xl w-full mx-auto px-4 py-8 space-y-6">
    <div>
      <h1 class="text-2xl font-extrabold text-slate-900">Hồ sơ sức khỏe &amp; Liên kết người thân</h1>
      <p class="text-sm text-slate-500">Quản lý thông tin y tế, tiền sử bệnh lý và kết nối tài khoản gia đình.</p>
    </div>

    <div class="grid lg:grid-cols-3 gap-6">
      <div class="lg:col-span-2 bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
        <div class="flex items-center justify-between">
          <h2 class="text-lg font-bold text-slate-900">Danh sách hồ sơ người cao tuổi</h2>
          <button type="button" class="px-3.5 py-2 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-xs font-semibold transition">
            <i class="fa-solid fa-plus mr-1"></i> Thêm hồ sơ
          </button>
        </div>
        <div class="p-6 rounded-2xl bg-slate-50 border border-dashed border-slate-300 text-center text-slate-500 text-sm">
          Chưa có hồ sơ sức khỏe nào. Nhấn <strong>Thêm hồ sơ</strong> để tạo mới.
        </div>
      </div>

      <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
        <h2 class="text-lg font-bold text-slate-900">Liên kết tài khoản người thân</h2>
        <p class="text-xs text-slate-500">Gửi lời mời kết nối bằng số điện thoại để cùng theo dõi lịch chăm sóc.</p>
        <div class="space-y-3">
          <input type="tel" placeholder="Nhập số điện thoại người thân..."
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
          <button type="button" class="w-full py-2.5 rounded-xl bg-brand-50 hover:bg-brand-100 text-brand-700 font-semibold text-sm border border-brand-200 transition">
            Gửi lời mời liên kết
          </button>
        </div>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
