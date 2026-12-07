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
      <h1 class="text-2xl font-extrabold text-slate-900">Lời mời kết nối người thân</h1>
      <p class="text-sm text-slate-500">Chấp nhận hoặc từ chối lời mời liên kết từ con cháu và người thân trong gia đình.</p>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm text-center py-12 text-slate-500">
      <div class="w-14 h-14 rounded-2xl bg-brand-50 text-brand-600 flex items-center justify-center mx-auto mb-3">
        <i class="fa-solid fa-user-group text-xl"></i>
      </div>
      <p class="font-semibold text-slate-700">Không có lời mời nào đang chờ</p>
      <p class="text-sm mt-1">Khi người thân gửi yêu cầu kết nối, lời mời sẽ hiển thị tại đây.</p>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
