<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col bg-slate-50 ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-6xl w-full mx-auto px-4 py-8 space-y-6">
    <!-- Header -->
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Đăng ký Ca làm việc &amp; Quản lý Số lượng ca</h1>
        <p class="text-sm text-slate-500">
          Bạn có thể đăng ký ca làm việc trong ngày hoặc đăng ký trước tối đa
          <strong>${rules.allowAdvance ? rules.maxAdvanceDays : 0} ngày</strong> (không bắt buộc đăng ký trước).
        </p>
      </div>
      <a href="${pageContext.request.contextPath}/caregiver/shifts"
         class="px-4 py-2.5 rounded-xl bg-white hover:bg-slate-100 border border-slate-200 text-sm font-semibold text-slate-700 shadow-sm transition inline-flex items-center gap-2">
        <i class="fa-solid fa-clipboard-list text-brand-600"></i>
        <span>Xem ca được giao (Booking)</span>
      </a>
    </div>

    <!-- Thông báo -->
    <c:if test="${not empty param.registered && param.registered != '0'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm font-medium text-emerald-800 flex items-center gap-2">
        <i class="fa-solid fa-circle-check"></i>
        <span>Đã đăng ký thành công <strong>${param.registered}</strong> ca làm việc!</span>
      </div>
    </c:if>
    <c:if test="${not empty param.error}">
      <div class="rounded-2xl bg-rose-50 border border-rose-200 px-4 py-3 text-sm font-medium text-rose-800 flex items-center gap-2">
        <i class="fa-solid fa-triangle-exclamation"></i>
        <span><c:out value="${param.error}" /></span>
      </div>
    </c:if>
    <c:if test="${param.cancelled == '1'}">
      <div class="rounded-2xl bg-amber-50 border border-amber-200 px-4 py-3 text-sm font-medium text-amber-800 flex items-center gap-2">
        <i class="fa-solid fa-ban"></i>
        <span>Đã hủy đăng ký ca làm việc thành công.</span>
      </div>
    </c:if>

    <!-- KPI tổng quan số lượng ca -->
    <div class="grid sm:grid-cols-3 gap-4">
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Số ca đăng ký hôm nay</div>
        <div class="text-2xl font-extrabold text-brand-700 mt-1">
          ${todayRegistered} <span class="text-sm font-semibold text-slate-400">/ ${rules.maxPerCaregiver} ca</span>
        </div>
        <div class="text-xs text-slate-500 mt-1">Hạn mức tối đa mỗi ngày theo quy định quản lý</div>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Tổng ca đã đăng ký (${rules.allowAdvance ? '7 ngày tới' : 'Hôm nay'})</div>
        <div class="text-2xl font-extrabold text-emerald-600 mt-1">${totalWeekRegistered} ca</div>
        <div class="text-xs text-slate-500 mt-1">Bạn có thể thêm hoặc hủy ca bất cứ lúc nào</div>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Ca đã được khách đặt (Booking)</div>
        <div class="text-2xl font-extrabold text-indigo-600 mt-1">${totalWeekBookings} ca</div>
        <div class="text-xs text-slate-500 mt-1">Số ca thực tế đã có lịch hẹn</div>
      </div>
    </div>

    <!-- Form Đăng ký ca làm việc -->
    <form action="${pageContext.request.contextPath}/caregiver/register-shifts" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-5">
      <input type="hidden" name="action" value="register" />

      <div class="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 pb-3">
        <div class="flex items-center gap-2.5">
          <div class="w-9 h-9 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center">
            <i class="fa-solid fa-calendar-plus"></i>
          </div>
          <div>
            <h2 class="text-base font-bold text-slate-900">Đăng ký ca làm việc mới</h2>
            <p class="text-xs text-slate-500">
              Chọn ngày hôm nay hoặc chọn trước nhiều ngày (tối đa ${rules.allowAdvance ? rules.maxAdvanceDays : 0} ngày tới)
            </p>
          </div>
        </div>
        <div class="flex items-center gap-2">
          <button type="button" onclick="selectTodayOnly()"
                  class="px-3 py-1.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-xs font-semibold text-slate-700 transition">
            Chỉ chọn hôm nay
          </button>
          <c:if test="${rules.allowAdvance}">
            <button type="button" onclick="selectAllDays()"
                    class="px-3 py-1.5 rounded-xl bg-brand-50 hover:bg-brand-100 text-xs font-semibold text-brand-700 transition">
              Chọn cả tuần
            </button>
          </c:if>
        </div>
      </div>

      <!-- Bước 1: Chọn ngày -->
      <div>
        <label class="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">
          1. Chọn ngày làm việc (tối đa ${rules.maxPerCaregiver} ca/ngày)
        </label>
        <div class="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-7 gap-2.5">
          <c:forEach var="d" items="${dailyStats}">
            <c:set var="isFull" value="${d.registeredCount >= rules.maxPerCaregiver}" />
            <label class="relative flex flex-col p-3 rounded-2xl border transition cursor-pointer ${isFull ? 'bg-slate-100 border-slate-200 opacity-60 cursor-not-allowed' : 'bg-white border-slate-200 hover:border-brand-500'}">
              <div class="flex items-center justify-between gap-1">
                <span class="text-xs font-extrabold ${d.today ? 'text-brand-700' : 'text-slate-800'}">
                  ${d.today ? 'Hôm nay' : d.dayLabel}
                </span>
                <input type="checkbox" name="workDates" value="${d.dateStr}"
                       data-today="${d.today}"
                       ${d.today && !isFull ? 'checked' : ''}
                       ${isFull ? 'disabled' : ''}
                       class="day-checkbox rounded text-brand-600 focus:ring-brand-500" />
              </div>
              <div class="text-sm font-bold text-slate-900 mt-1">${d.displayDate}</div>
              <div class="text-[11px] mt-1 font-semibold ${isFull ? 'text-amber-700' : 'text-slate-500'}">
                Đã ĐK: ${d.registeredCount}/${rules.maxPerCaregiver}
              </div>
            </label>
          </c:forEach>
        </div>
      </div>

      <!-- Bước 2: Chọn khung ca -->
      <div>
        <label class="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">
          2. Chọn khung ca làm việc
        </label>
        <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-3">
          <label class="flex items-center gap-3 p-3.5 rounded-2xl border border-slate-200 hover:border-brand-500 cursor-pointer transition bg-amber-50/40">
            <input type="checkbox" name="shiftSlots" value="MORNING" class="rounded text-brand-600 focus:ring-brand-500 w-4 h-4" />
            <div>
              <div class="text-sm font-bold text-slate-900"><i class="fa-solid fa-sun text-amber-500 mr-1"></i> Ca Sáng</div>
              <div class="text-xs text-slate-500">07:00 &ndash; 11:30</div>
            </div>
          </label>

          <label class="flex items-center gap-3 p-3.5 rounded-2xl border border-slate-200 hover:border-brand-500 cursor-pointer transition bg-sky-50/40">
            <input type="checkbox" name="shiftSlots" value="AFTERNOON" class="rounded text-brand-600 focus:ring-brand-500 w-4 h-4" />
            <div>
              <div class="text-sm font-bold text-slate-900"><i class="fa-solid fa-cloud-sun text-sky-500 mr-1"></i> Ca Chiều</div>
              <div class="text-xs text-slate-500">13:00 &ndash; 17:30</div>
            </div>
          </label>

          <label class="flex items-center gap-3 p-3.5 rounded-2xl border border-slate-200 hover:border-brand-500 cursor-pointer transition bg-indigo-50/40">
            <input type="checkbox" name="shiftSlots" value="EVENING" class="rounded text-brand-600 focus:ring-brand-500 w-4 h-4" />
            <div>
              <div class="text-sm font-bold text-slate-900"><i class="fa-solid fa-moon text-indigo-500 mr-1"></i> Ca Tối</div>
              <div class="text-xs text-slate-500">18:00 &ndash; 22:00</div>
            </div>
          </label>

          <label class="flex items-center gap-3 p-3.5 rounded-2xl border border-slate-200 hover:border-brand-500 cursor-pointer transition bg-slate-100/70">
            <input type="checkbox" name="shiftSlots" value="NIGHT" class="rounded text-brand-600 focus:ring-brand-500 w-4 h-4" />
            <div>
              <div class="text-sm font-bold text-slate-900"><i class="fa-solid fa-star-and-crescent text-slate-600 mr-1"></i> Ca Đêm</div>
              <div class="text-xs text-slate-500">22:00 &ndash; 06:00</div>
            </div>
          </label>
        </div>
      </div>

      <!-- Ghi chú & Submit -->
      <div class="flex flex-col sm:flex-row gap-3 items-end">
        <div class="flex-1 w-full">
          <label class="block text-xs font-semibold text-slate-600 mb-1">Ghi chú (tùy chọn)</label>
          <input type="text" name="note" maxlength="200" placeholder="VD: Có thể nhận ca khu vực Quận 1, Quận 3..."
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>
        <button type="submit"
                class="w-full sm:w-auto px-6 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-bold shadow-sm transition inline-flex items-center justify-center gap-2">
          <i class="fa-solid fa-check"></i>
          <span>Xác nhận đăng ký ca</span>
        </button>
      </div>
    </form>

    <!-- Bảng Quản lý số lượng ca theo từng ngày -->
    <div class="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
      <div class="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
        <h2 class="text-base font-bold text-slate-900">Quản lý số lượng ca làm việc theo ngày</h2>
        <span class="text-xs text-slate-500">Tối đa ${rules.maxPerCaregiver} ca/ngày</span>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-xs font-bold uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th class="px-6 py-3">Ngày</th>
              <th class="px-6 py-3">Số ca đã đăng ký</th>
              <th class="px-6 py-3">Booking được giao</th>
              <th class="px-6 py-3">Chi tiết khung ca &amp; Thao tác</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100">
            <c:forEach var="d" items="${dailyStats}">
              <tr class="hover:bg-slate-50/70 transition">
                <td class="px-6 py-4 whitespace-nowrap">
                  <div class="font-bold text-slate-900">${d.today ? 'Hôm nay' : d.dayLabel}</div>
                  <div class="text-xs text-slate-500">${d.displayDate}</div>
                </td>

                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2.5 py-1 rounded-lg text-xs font-extrabold ${d.registeredCount >= rules.maxPerCaregiver ? 'bg-amber-100 text-amber-800' : (d.registeredCount > 0 ? 'bg-emerald-100 text-emerald-800' : 'bg-slate-100 text-slate-600')}">
                    ${d.registeredCount} / ${rules.maxPerCaregiver} ca
                  </span>
                </td>

                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2.5 py-1 rounded-lg bg-indigo-50 text-indigo-700 text-xs font-bold">
                    ${d.bookingCount} ca
                  </span>
                </td>

                <td class="px-6 py-4">
                  <c:choose>
                    <c:when test="${empty d.registrations}">
                      <span class="text-xs text-slate-400 italic">Chưa đăng ký ca nào</span>
                    </c:when>
                    <c:otherwise>
                      <div class="flex flex-wrap gap-2">
                        <c:forEach var="reg" items="${d.registrations}">
                          <div class="inline-flex items-center gap-2 px-3 py-1.5 rounded-xl bg-brand-50 border border-brand-200 text-xs font-semibold text-brand-800">
                            <span>${reg.shiftSlotLabel} (${reg.startTime}–${reg.endTime})</span>
                            <c:if test="${not empty reg.note}">
                              <span class="text-slate-500 font-normal">&bull; <c:out value="${reg.note}" /></span>
                            </c:if>
                            <form action="${pageContext.request.contextPath}/caregiver/register-shifts" method="POST" class="inline"
                                  onsubmit="return confirm('Hủy đăng ký ${reg.shiftSlotLabel} ngày ${d.displayDate}?');">
                              <input type="hidden" name="action" value="cancel" />
                              <input type="hidden" name="registrationId" value="${reg.registrationId}" />
                              <button type="submit" class="text-rose-600 hover:text-rose-800 font-bold ml-1" title="Hủy đăng ký ca này">
                                <i class="fa-solid fa-xmark"></i>
                              </button>
                            </form>
                          </div>
                        </c:forEach>
                      </div>
                    </c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </main>

  <script>
    function selectTodayOnly() {
      document.querySelectorAll('.day-checkbox').forEach(cb => {
        if (!cb.disabled) {
          cb.checked = (cb.dataset.today === 'true');
        }
      });
    }
    function selectAllDays() {
      document.querySelectorAll('.day-checkbox').forEach(cb => {
        if (!cb.disabled) {
          cb.checked = true;
        }
      });
    }
  </script>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
