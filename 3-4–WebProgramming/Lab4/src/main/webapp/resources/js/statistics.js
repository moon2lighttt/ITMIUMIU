document.addEventListener("DOMContentLoaded",  () => {

    const modal = document.getElementById("confirmModalWindow");
    const openButton = document.getElementById("openModalWindow");
    const closeButton = document.getElementById("closeModalWindow");

    openButton.addEventListener("click", () => {modal.hidden = false;});
    closeButton.addEventListener("click", () => {modal.hidden = true;});

    modal.addEventListener("click", (event) => {
        if (event.target === modal) {
            modal.hidden = true;
        }
    });

});