document.addEventListener("DOMContentLoaded", () => {
  const loginForm = document.getElementById("loginForm");
  const errorMessage = document.getElementById("errorMessage");
  const submitBtn = document.getElementById("submitBtn");

  loginForm.addEventListener("submit", (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    if (!username) {
      errorMessage.textContent = "用户名不能为空";
      errorMessage.style.display = "block";
      return;
    }

    // 隐藏错误信息
    errorMessage.style.display = "none";

    // 登录成功后的动效体验
    submitBtn.textContent = "登录中...";
    submitBtn.style.opacity = "0.8";
    submitBtn.disabled = true;

    // 设置Cookie (有效期为1天)
    const expirationDate = new Date();
    expirationDate.setDate(expirationDate.getDate() + 1);
    document.cookie = `username=${username}; expires=${expirationDate.toUTCString()}; path=/`;

    // 模拟网络延迟平滑过渡
    setTimeout(() => {
      window.location.href = "index.html";
    }, 300);
  });
});