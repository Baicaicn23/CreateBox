document.addEventListener("DOMContentLoaded", () => {
    const memberList = document.getElementById("member-list");
    const addMemberButton = document.getElementById("add-member");
    const memberTemplate = document.getElementById("member-row-template");

    if (!memberList || !addMemberButton || !memberTemplate) {
        return;
    }

    // 删除行后重新编号，避免提交 members[0]、members[2] 这样的稀疏索引。
    const reindexMemberRows = () => {
        const rows = memberList.querySelectorAll(".member-row");
        rows.forEach((row, index) => {
            row.querySelectorAll("[name]").forEach((input) => {
                input.name = input.name.replace(/members\[\d+]/g, `members[${index}]`);
            });
        });
    };

    addMemberButton.addEventListener("click", () => {
        const index = memberList.querySelectorAll(".member-row").length;
        const wrapper = document.createElement("div");
        wrapper.innerHTML = memberTemplate.innerHTML.replaceAll("__INDEX__", index).trim();
        memberList.appendChild(wrapper.firstElementChild);
        reindexMemberRows();
    });

    memberList.addEventListener("click", (event) => {
        if (!event.target.classList.contains("remove-member")) {
            return;
        }
        if (memberList.querySelectorAll(".member-row").length === 1) {
            return;
        }
        event.target.closest(".member-row").remove();
        reindexMemberRows();
    });
});

