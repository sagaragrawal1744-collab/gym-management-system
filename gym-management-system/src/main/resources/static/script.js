const API = "http://localhost:8080/members";

let editMemberId = null;

// 🔥 GET LOGIN DATA
const role = localStorage.getItem("role");
const memberId = localStorage.getItem("memberId");

// 🔐 LOGIN CHECK
if(!role){
window.location.href = "login.html";
}

// ------------------- LOAD MEMBERS -------------------
function loadMembers(){

fetch(API + "?role=" + role + "&memberId=" + memberId)
.then(res => res.json())
.then(data => {

let table = document.getElementById("membersTable");
table.innerHTML = "";

data.forEach(member => {

    // 🔒 MEMBER CAN SEE ONLY HIMSELF
    if(role === "MEMBER" && member.memberId != memberId) return;

    table.innerHTML += `
<tr>
<td>${member.memberId}</td>
<td>${member.name ?? ''}</td>
<td>${member.age ?? ''}</td>
<td>${member.phone ?? ''}</td>
<td>${member.plan ?? ''}</td>
<td>${member.status ?? ''}</td>
<td>${member.membershipType ?? ''}</td>

<td>

${role !== "MEMBER" ? `
<button onclick="editMember(${member.memberId})">Edit</button>
<button onclick="deleteMember(${member.memberId})">Delete</button>
` : ``}

</td>

</tr>
`;

});

});
}

// ------------------- ADD / UPDATE -------------------
function addMember(){

// 🔒 MEMBER CANNOT ADD
if(role === "MEMBER"){
alert("Access Denied");
return;
}

let member = {

name: document.getElementById("name").value,
age: parseInt(document.getElementById("age").value),
phone: document.getElementById("phone").value,
plan: document.getElementById("plan").value,
status: document.getElementById("status").value,
membershipType: document.getElementById("membershipType").value

};

let method = "POST";
let url = API + "?role=" + role;

// 🔥 EDIT CASE
if(editMemberId != null){
method = "PUT";
url = API + "/" + editMemberId + "?role=" + role + "&memberId=" + memberId;
}

fetch(url, {
method: method,
headers: { "Content-Type": "application/json" },
body: JSON.stringify(member)
})
.then(() => {
alert("Saved Successfully");
resetForm();
loadMembers();
});
}

// ------------------- EDIT MEMBER -------------------
function editMember(id){

// 🔒 MEMBER CANNOT EDIT
if(role === "MEMBER"){
alert("Access Denied");
return;
}

fetch(API + "/" + id + "?role=" + role + "&memberId=" + memberId)
.then(res => res.json())
.then(member => {

document.getElementById("name").value = member.name;
document.getElementById("age").value = member.age;
document.getElementById("phone").value = member.phone;
document.getElementById("plan").value = member.plan;
document.getElementById("status").value = member.status;
document.getElementById("membershipType").value = member.membershipType;

// 🔥 IMPORTANT
editMemberId = id;

});
}

// ------------------- DELETE -------------------
function deleteMember(id){

// 🔒 MEMBER CANNOT DELETE
if(role === "MEMBER"){
alert("Access Denied");
return;
}

if(confirm("Are you sure?")){

fetch(API + "/" + id + "?role=" + role, {
method: "DELETE"
})
.then(() => loadMembers());

}
}

// ------------------- RESET FORM -------------------
function resetForm(){

document.getElementById("name").value = "";
document.getElementById("age").value = "";
document.getElementById("phone").value = "";
document.getElementById("plan").value = "";
document.getElementById("status").value = "";
document.getElementById("membershipType").value = "";

editMemberId = null;
}


//-----------------LOAD PROFILE IMAGE------------------
function loadProfile(){

let id = memberId;

fetch(API + "/members/" + id + "?role=" + role + "&memberId=" + memberId)
.then(res=>res.json())
.then(m=>{

let img = document.getElementById("navProfile");

if(m.photo){
img.src = "http://localhost:8080/uploads/" + m.photo;
}else{
img.src = DEFAULT_AVATAR;
}

});
}

// ------------------- INIT -------------------
loadMembers()