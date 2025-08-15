document.addEventListener("DOMContentLoaded", () => { //ページのDOMが完全に読み込まれたら中の処理を開始する

  // HTML上の各要素をJSで操作できるよう変数に取得
  const calendar = document.getElementById("calendar");
  const monthYear = document.getElementById("monthYear");
  const selectedDateTitle = document.getElementById("selectedDateTitle");
  const timeSlots = document.getElementById("timeSlots");
  const reserveBtn = document.getElementById("reserveBtn");

  // 今日の日付情報を取得
  const today = new Date();
  const currentYear = today.getFullYear();
  const currentMonth = today.getMonth(); // currentMonthは0-11なので表示用に +1 補正する

  let selectedDate = null;
  let selectedTime = null;

  monthYear.textContent = `${currentYear}年${currentMonth + 1}月`; // 見出しに年月を表示

  // --- カレンダーの空き状況をDBから取得 ---
  fetch(`/api/calendar-status?year=${currentYear}&month=${currentMonth + 1}`)
    .then(res => res.json())
    .then(statusData => {
      const firstDayOfWeek = new Date(currentYear, currentMonth, 1).getDay(); // 月の初日が週の何曜日か(0=日曜)を取得
      const totalDays = new Date(currentYear, currentMonth + 1, 0).getDate(); // 月の日数を取得

      // 空のセルで週のスタートを調整
      for (let i = 0; i < firstDayOfWeek; i++) {
        calendar.appendChild(document.createElement("div"));
      }

      // 日付セル作成
      for (let day = 1; day <= totalDays; day++) {
        const dayDiv = document.createElement("div");
        dayDiv.className = "calendar-day";

        const dateKey = `${currentYear}-${String(currentMonth + 1).padStart(2,"0")}-${String(day).padStart(2,"0")}`;
        const cellDate = new Date(currentYear, currentMonth, day); // 日付オブジェクト生成
        cellDate.setHours(0, 0, 0, 0); // 時刻を0にして比較用に整形

        // まず過去日チェック
        let mark;
        if (cellDate <= today) {
          // 今日以前 → 強制的に ✕
          mark = "✕";
        } else {
          // 今日以降 → APIのデータを反映（データがなければ 〇）
          mark = statusData[day] || "〇";
        }

        // マークのクラス付与
        let markClass = "";
        if (mark === "〇") markClass = "mark-circle";
        else if (mark === "△") markClass = "mark-triangle";
        else if (mark === "✕") markClass = "mark-cross";

        // セルのHTML
        dayDiv.innerHTML = `
          <div class="day-label">${day}日</div>
          <div class="day-mark ${markClass}">${mark}</div>
        `;

        if (mark !== "✕") {
          // 選択可能な日のみクリックイベントを登録
          dayDiv.addEventListener("click", () => {
            selectedDate = dateKey;
            selectedDateTitle.textContent = `${selectedDate}`;
            renderTimeSlots(selectedDate);
            reserveBtn.disabled = true;
            selectedTime = null;
          });
        } else {
          // ✕の日は半透明表示
          dayDiv.style.opacity = 0.5;
        }

        calendar.appendChild(dayDiv);
      }
    })
    .catch(err => console.error("カレンダー取得失敗:", err));

  // --- 時間スロット描画 ---
  function renderTimeSlots(dateStr) {
    timeSlots.innerHTML = "";
    const times = [
      "11:00","11:30","12:00","12:30","13:00","13:30","14:00","14:30",
      "15:00","15:30","16:00","16:30","17:00","17:30","18:00","18:30",
      "19:00","19:30","20:00"
    ];
  
    // DBからその日の予約時間を取得
    fetch(`/api/reservations/details?date=${dateStr}`)
      .then(res => res.json())
      .then(reservations => {
        const reservedTimes = reservations.map(r => r.reservationTime.slice(0,5));

        times.forEach(time => {
          const slotDiv = document.createElement("div");
          slotDiv.className = "time-slot";

          const status = reservedTimes.includes(time) ? "✕" : "〇";
          const statusSpan = document.createElement("span");
          statusSpan.className = "slot-status";
          statusSpan.textContent = status;
          if (status === "〇") statusSpan.classList.add("status-ok");
          if (status === "✕") statusSpan.classList.add("status-ng");

          const timeBtn = document.createElement("button");
          timeBtn.textContent = time;
          timeBtn.disabled = status === "✕";

          timeBtn.addEventListener("click", (e) => {
            selectedTime = time;
            reserveBtn.disabled = false;

            document.querySelectorAll(".time-slot button").forEach(btn => {
              btn.classList.remove("selected");
            });
            e.target.classList.add("selected");
          });

          slotDiv.appendChild(statusSpan);
          slotDiv.appendChild(timeBtn);
          timeSlots.appendChild(slotDiv);
        });
      })
      .catch(err => console.error("時間スロット取得失敗:", err));
  }

  // --- 予約確定ボタン ---
  reserveBtn.addEventListener("click", () => {
    if (!selectedDate || !selectedTime) return;

    reserveBtn.disabled = true;
    reserveBtn.textContent = "送信中...";

    const reservationData = {
      userId: 1,
      carePlanId: 1,
      reservationDate: selectedDate,
      reservationTime: selectedTime,
      status: "scheduled",
      memo: ""
    };

    fetch("/api/reservations", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(reservationData)
    })
    .then(response => {
      if (!response.ok) {
        return response.text().then(text => { throw new Error(text); });
      }
      return response.json();
    })
    .then(data => {
      alert(`予約完了：${selectedDate} ${selectedTime}`);
      renderTimeSlots(selectedDate); // 最新の予約状況で再描画
      reserveBtn.textContent = "予約を確定する";
    })
    .catch(error => {
      console.error("予約失敗:", error);
      alert("予約に失敗しました");
      reserveBtn.disabled = false;
      reserveBtn.textContent = "予約を確定する";
    });
  });
});
