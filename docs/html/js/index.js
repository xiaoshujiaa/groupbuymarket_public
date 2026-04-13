// 1. 获取 Cookie 函数
function getCookie(name) {
    let cookieArr = document.cookie.split(";");
    for(let i = 0; i < cookieArr.length; i++) {
        let cookiePair = cookieArr[i].split("=");
        if(name == cookiePair[0].trim()) {
            return decodeURIComponent(cookiePair[1]);
        }
    }
    // 本地测试小贴士：如果你在没有启动后端的环境下测试导致无法登录，可以临时把这里改成 return "test_user";
    return null;
}

// 2. 随机生成交易号
function generateRandomNumber(length) {
    let result = '';
    for (let i = 0; i < length; i++) {
        result += Math.floor(Math.random() * 10); // 生成 0-9 之间的随机数
    }
    return result;
}

// 3. 倒计时逻辑（完整实现）
class Countdown {
    constructor(element, initialTime) {
        this.element = element;
        this.remaining = this.parseTime(initialTime);
        this.timer = null;
        this.start();
    }

    parseTime(timeString) {
        if (!timeString || !timeString.includes(':')) return 0;
        const parts = timeString.split(':').map(Number);
        if (parts.length === 3) {
            return parts[0] * 3600 + parts[1] * 60 + parts[2];
        }
        return 0;
    }

    formatTime(seconds) {
        const h = Math.floor(seconds / 3600).toString().padStart(2, '0');
        const m = Math.floor((seconds % 3600) / 60).toString().padStart(2, '0');
        const s = (seconds % 60).toString().padStart(2, '0');
        return `${h}:${m}:${s}`;
    }

    update() {
        this.remaining--;
        if (this.remaining <= 0) {
            this.element.textContent = '00:00:00';
            this.stop();
            return;
        }
        this.element.textContent = this.formatTime(this.remaining);
    }

    start() {
        this.timer = setInterval(() => this.update(), 1000);
    }

    stop() {
        clearInterval(this.timer);
    }
}

// 4. 轮播图逻辑 (包裹在 DOMContentLoaded 中确保元素已加载)
document.addEventListener('DOMContentLoaded', function() {
    const swiperWrapper = document.querySelector('.swiper-wrapper');
    const pagination = document.querySelector('.swiper-pagination');

    if (!swiperWrapper || !pagination) return;

    let currentIndex = 0;

    // 创建分页点
    for(let i=0; i<3; i++) {
        const dot = document.createElement('div');
        dot.className = `swiper-dot${i===0 ? ' active' : ''}`;
        pagination.appendChild(dot);
    }

    // 自动轮播
    setInterval(() => {
        currentIndex = (currentIndex + 1) % 3;
        swiperWrapper.style.transform = `translateX(-${currentIndex * 100}%)`;
        document.querySelectorAll('.swiper-dot').forEach((dot, index) => {
            dot.className = `swiper-dot${index === currentIndex ? ' active' : ''}`;
        });
    }, 3000);
});