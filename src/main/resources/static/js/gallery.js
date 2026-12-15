
(() => {
  const imgs = [...document.querySelectorAll('.thumbs img')], box = document.getElementById('box'), big = document.getElementById('big');
  let list = imgs, i = 0, startX = 0;
  const show = n => { i = (n + list.length) % list.length; big.src = list[i].src; };
  document.querySelectorAll('[data-tab]').forEach(b => b.onclick = () => {
    imgs.forEach(m => m.hidden = b.dataset.tab !== 'all' && m.dataset.s !== b.dataset.tab);
    list = imgs.filter(m => !m.hidden);
  });
  imgs.forEach(m => m.onclick = () => { show(list.indexOf(m)); box.showModal(); });
  document.getElementById('prev').onclick = () => show(i - 1);
  document.getElementById('next').onclick = () => show(i + 1);
  document.getElementById('x').onclick = () => box.close();
  document.getElementById('full').onclick = () => document.fullscreenElement ? document.exitFullscreen() : box.requestFullscreen?.();
  big.onclick = () => big.classList.toggle('zoom');
  box.onkeydown = e => { if (e.key === 'ArrowLeft') show(i - 1); if (e.key === 'ArrowRight') show(i + 1); };
  box.ontouchstart = e => startX = e.touches[0].clientX;
  box.ontouchend = e => { const d = e.changedTouches[0].clientX - startX; if (!big.classList.contains('zoom') && Math.abs(d) > 50) show(i + (d < 0 ? 1 : -1)); };
})();
