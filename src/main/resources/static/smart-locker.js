document.addEventListener('DOMContentLoaded', function() {

    const notifBtn = document.querySelector('.notif-btn');
    if (notifBtn) {
        notifBtn.addEventListener('click', function() {
            alert('Belum ada notifikasi baru. Status locker aman!');
        });
    }

    const menuItems = document.querySelectorAll('.sidebar-menu li');
    menuItems.forEach(function(item) {
        item.addEventListener('click', function() {
            menuItems.forEach(function(m) {
                m.classList.remove('active');
            });
            this.classList.add('active');
        });
    });

    const searchInput = document.getElementById('searchEquipment');
    if (searchInput) {
        searchInput.addEventListener('keyup', function() {
            const kataKunci = this.value.toLowerCase();
            const semuaKartu = document.querySelectorAll('.equip-card');

            semuaKartu.forEach(function(kartu) {
                const teksKartu = kartu.textContent.toLowerCase();
                kartu.style.display = teksKartu.includes(kataKunci) ? 'flex' : 'none';
            });
        });
    }

    const filterTabs = document.querySelectorAll('.filter-tab');
    if (filterTabs.length > 0) {
        filterTabs.forEach(function(tab) {
            tab.addEventListener('click', function() {
                filterTabs.forEach(function(t) {
                    t.classList.remove('active');
                });
                this.classList.add('active');

                const filterDipilih = this.getAttribute('data-filter');
                const semuaPeminjaman = document.querySelectorAll('.rental-item-card');

                semuaPeminjaman.forEach(function(item) {
                    const statusItem = item.getAttribute('data-status');
                    if (filterDipilih === 'ALL' || statusItem === filterDipilih) {
                        item.style.display = 'flex';
                    } else {
                        item.style.display = 'none';
                    }
                });
            });
        });
    }

});