export function formatDate(t) {
    t = t || Date.now();
    const time = new Date(t);
    let str = time.getMonth() < 9 ? '0' + (time.getMonth() + 1) : time.getMonth() + 1;
    str += '-';
    str += time.getDate() < 10 ? '0' + time.getDate() : time.getDate();
    str += ' ';
    str += time.getHours();
    str += ':';
    str += time.getMinutes() < 10 ? '0' + time.getMinutes() : time.getMinutes();
    return str;
}

export function formateTime(time) {
    const second = 1000;
    const minute = second * 60;
    const hour = minute * 60;
    const day = hour * 24;
    const now = new Date().getTime();
    const diffValue = now - time;

    const secondC = diffValue / second;
    const minC = diffValue / minute;
    const hourC = diffValue / hour;
    const dayC = diffValue / day;

    if (dayC >= 1) {
        return parseInt(dayC) + '\u5929';
    } else if (hourC >= 1) {
        return parseInt(hourC) + '\u5c0f\u65f6';
    } else if (minC >= 1) {
        return parseInt(minC) + '\u5206\u949f';
    } else if (secondC >= 1) {
        return parseInt(secondC) + '\u79d2';
    }

    return '0\u79d2';
}
