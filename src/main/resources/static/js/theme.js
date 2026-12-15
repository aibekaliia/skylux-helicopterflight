// Dark / Light theme. The choice is saved in the browser.
if (localStorage.getItem('theme') === 'dark') document.documentElement.dataset.theme = 'dark';
document.addEventListener('DOMContentLoaded', () => {
  const b = document.createElement('button');
  b.type = 'button'; b.className = 'theme-btn'; b.textContent = '◐'; b.title = 'Dark / Light';
  b.onclick = () => {
    const dark = document.documentElement.dataset.theme !== 'dark';
    document.documentElement.dataset.theme = dark ? 'dark' : '';
    localStorage.setItem('theme', dark ? 'dark' : 'light');
  };
  const bar = document.querySelector('.topbar:not(.admin)');
  if (!bar) return;
  bar.querySelector('.right').append(b);
  const def = bar.querySelector('.right').dataset.themeDefault;
  if (!localStorage.getItem('theme') && def === 'dark') document.documentElement.dataset.theme = 'dark';
  const menu = bar.querySelector('.menu'), open = document.createElement('button');
  open.type = 'button'; open.className = 'menu-btn'; open.textContent = '☰ Menu';
  open.onclick = e => { e.stopPropagation(); menu.classList.toggle('open'); };
  bar.prepend(open);
  document.addEventListener('click', e => { if (!menu.contains(e.target) || e.target.closest('a')) menu.classList.remove('open'); });
  document.addEventListener('keydown', e => { if (e.key === 'Escape') menu.classList.remove('open'); });
});
