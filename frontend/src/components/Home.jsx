import React, { useEffect, useState } from 'react';
import './Home.css';
import { apibaseurl, callApi, imgurl } from '../lib';
import ProgressBar from './ProgressBar';

const Home = () => {

    const [fullname, setFullname] = useState("");
    const [isProgress, setIsProgress] = useState(false);

    const [activeMenu, setActiveMenu] = useState("Roles");

    const [roleName, setRoleName] = useState("");
    const [menuName, setMenuName] = useState("");

    const [selectedRole, setSelectedRole] = useState("");
    const [selectedMenus, setSelectedMenus] = useState([]);

    const [roleOptions, setRoleOptions] = useState([]);
    const [menuOptions, setMenuOptions] = useState([]);
    const [users, setUsers] = useState([]);

    const [sideMenus, setSideMenus] = useState([
        { menu: "Dashboard", icon: "dashboard.png" },
        { menu: "My Task", icon: "mytask.png" },
        { menu: "Task Manager", icon: "taskmanager.png" },
        { menu: "User Manager", icon: "usermanager.png" },
        { menu: "My Profile", icon: "myprofile.png" }
    ]);

    // ================= TOKEN =================

    function getToken(){
        return localStorage.getItem("token") || "";
    }

    // ================= LOGOUT =================

    function logout(){
        localStorage.clear();
        window.location.replace("/");
    }

    // ================= INITIAL LOAD =================

    useEffect(() => {

        const token = getToken();

        if(token === ""){
            logout();
            return;
        }

        setIsProgress(true);

        callApi(
            "GET",
            apibaseurl + "/authservice/uinfo",
            null,
            null,
            loadUinfoResponse,
            token
        );

        loadRoles();
        loadMenus();
        loadUsers();

    }, []);

    // ================= USER INFO =================

    function loadUinfoResponse(res){

        setIsProgress(false);

        if(res.code === 200){

            setFullname(res.fullname);

            if(Array.isArray(res.menulist)){
                setSideMenus(res.menulist);
            }
        }
    }

    // ================= LOAD ROLES =================

    function loadRoles(){

        callApi(
            "GET",
            apibaseurl + "/roles",
            null,
            null,
            loadRolesResponse,
            getToken()
        );
    }

    function loadRolesResponse(res){

        if(Array.isArray(res)){
            setRoleOptions(res);
        }
    }

    // ================= LOAD MENUS =================

    function loadMenus(){

        callApi(
            "GET",
            apibaseurl + "/menus",
            null,
            null,
            loadMenusResponse,
            getToken()
        );
    }

    function loadMenusResponse(res){

        if(Array.isArray(res)){
            setMenuOptions(res);
        }
    }

    // ================= LOAD USERS =================

    function loadUsers(){

        setIsProgress(true);

        callApi(
            "GET",
            apibaseurl + "/authservice/users",
            null,
            null,
            loadUsersResponse,
            getToken()
        );
    }

    function loadUsersResponse(res){

        setIsProgress(false);

        if(Array.isArray(res)){
            setUsers(res);
        }
    }

    // ================= ADD ROLE =================

    function addRole(){

        if(roleName.trim() === ""){
            alert("Enter role name");
            return;
        }

        setIsProgress(true);

        callApi(
            "POST",
            apibaseurl + "/roles",
            {
                rolename: roleName
            },
            null,
            addRoleResponse,
            getToken()
        );
    }

    function addRoleResponse(res){

        setIsProgress(false);

        alert(res.message);

        if(res.code === 200){

            setRoleName("");
            loadRoles();
        }
    }

    // ================= ADD MENU =================

    function addMenu(){

        if(menuName.trim() === ""){
            alert("Enter menu name");
            return;
        }

        setIsProgress(true);

        callApi(
            "POST",
            apibaseurl + "/menus",
            {
                menu: menuName,
                icon: "dashboard.png"
            },
            null,
            addMenuResponse,
            getToken()
        );
    }

    function addMenuResponse(res){

        setIsProgress(false);

        alert(res.message);

        if(res.code === 200){

            setMenuName("");
            loadMenus();
        }
    }

    // ================= HANDLE MENU SELECT =================

    function handleMenuSelection(mid){

        if(selectedMenus.includes(mid)){

            setSelectedMenus(
                selectedMenus.filter((m)=>m !== mid)
            );

        }else{

            setSelectedMenus([...selectedMenus, mid]);
        }
    }

    // ================= MAP ROLE MENUS =================

    function mapRoleMenus(){

        if(selectedRole === ""){
            alert("Select role");
            return;
        }

        if(selectedMenus.length === 0){
            alert("Select menus");
            return;
        }

        setIsProgress(true);

        callApi(
            "POST",
            apibaseurl + "/rolemapping",
            {
                role: selectedRole,
                menus: selectedMenus
            },
            null,
            mapRoleMenusResponse,
            getToken()
        );
    }

    function mapRoleMenusResponse(res){

        setIsProgress(false);

        alert(res.message);

        if(res.code === 200){

            setSelectedRole("");
            setSelectedMenus([]);
        }
    }

    // ================= ROLES PAGE =================

    function renderRolesPage(){

        return(

            <div className='roles-content'>

                {/* HEADER */}

                <div className='roles-header'>

                    <div>
                        <small>ACCESS CONTROL</small>
                        <h1>Roles</h1>
                    </div>

                    <div className='stats-container'>

                        <div className='stats-box'>
                            <h2>{roleOptions.length}</h2>
                            <span>Roles</span>
                        </div>

                        <div className='stats-box'>
                            <h2>{menuOptions.length}</h2>
                            <span>Menus</span>
                        </div>

                    </div>

                </div>

                {/* FORMS */}

                <div className='top-forms'>

                    {/* CREATE ROLE */}

                    <div className='roles-box'>

                        <div className='box-title'>
                            <div className='icon'>R</div>
                            <h3>Create Role</h3>
                        </div>

                        <div className='roles-form'>

                            <input
                                type='text'
                                placeholder='Role name'
                                value={roleName}
                                onChange={(e)=>setRoleName(e.target.value)}
                            />

                            <button onClick={()=>addRole()}>
                                Add Role
                            </button>

                        </div>

                    </div>

                    {/* CREATE MENU */}

                    <div className='roles-box'>

                        <div className='box-title'>
                            <div className='icon'>M</div>
                            <h3>Create Menu</h3>
                        </div>

                        <div className='roles-form'>

                            <input
                                type='text'
                                placeholder='Menu name'
                                value={menuName}
                                onChange={(e)=>setMenuName(e.target.value)}
                            />

                            <button onClick={()=>addMenu()}>
                                Add Menu
                            </button>

                        </div>

                    </div>

                </div>

                {/* PERMISSIONS */}

                <div className='permission-box'>

                    <small>PERMISSIONS</small>

                    <h1>Map Menus With Roles</h1>

                    <div className='permission-content'>

                        {/* LEFT */}

                        <div className='permission-left'>

                            <select
                                value={selectedRole}
                                onChange={(e)=>setSelectedRole(e.target.value)}
                            >

                                <option value=''>
                                    Select Role
                                </option>

                                {roleOptions.map((r)=>(

                                    <option
                                        key={r.role}
                                        value={r.role}
                                    >
                                        {r.rolename}
                                    </option>

                                ))}

                            </select>

                        </div>

                        {/* RIGHT */}

                        <div className='permission-right'>

                            {menuOptions.map((menu)=>(

                                <label
                                    className='permission-item'
                                    key={menu.mid}
                                >

                                    <input
                                        type='checkbox'
                                        checked={selectedMenus.includes(menu.mid)}
                                        onChange={()=>handleMenuSelection(menu.mid)}
                                    />

                                    {menu.menu}

                                </label>

                            ))}

                            <button onClick={()=>mapRoleMenus()}>
                                Add
                            </button>

                        </div>

                    </div>

                </div>

                {/* USERS TABLE */}

                <div className='users-box'>

                    <div className='users-header'>

                        <div>
                            <small>ADMIN</small>
                            <h1>Users</h1>
                        </div>

                        <button onClick={()=>loadUsers()}>
                            Refresh
                        </button>

                    </div>

                    <table>

                        <thead>

                            <tr>
                                <th>NAME</th>
                                <th>EMAIL</th>
                                <th>PHONE</th>
                                <th>ROLE</th>
                                <th>STATUS</th>
                            </tr>

                        </thead>

                        <tbody>

                            {users.map((u,index)=>(

                                <tr key={index}>

                                    <td>{u.fullname}</td>

                                    <td>{u.email}</td>

                                    <td>{u.phone}</td>

                                    <td>
                                        {
                                            u.role == 1
                                            ? "User"
                                            : u.role == 2
                                            ? "Manager"
                                            : u.role == 3
                                            ? "Admin"
                                            : "Unknown"
                                        }
                                    </td>

                                    <td>Active</td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

            </div>
        );
    }

    return (

        <div className='home'>

            {/* HEADER */}

            <div className='home-header'>

                <img src="/logo.png" alt='' />

                <div className='info'>

                    <span>{fullname}</span>

                    <img
                        src="/shutdown.png"
                        alt=''
                        onClick={()=>logout()}
                    />

                </div>

            </div>

            {/* WORKSPACE */}

            <div className='home-workspace'>

                {/* SIDEBAR */}

                <div className='home-menus'>

                    <ul>

                        {sideMenus.map((m)=>(

                            <li
                                key={m.menu}
                                className={activeMenu === m.menu ? 'active' : ''}
                                onClick={()=>setActiveMenu(m.menu)}
                            >

                                <img
                                    src={imgurl + m.icon}
                                    alt=''
                                />

                                <span>{m.menu}</span>

                            </li>

                        ))}

                    </ul>

                    <div
                        className={
                            activeMenu === "Roles"
                            ?
                            "role-menu-label active-role"
                            :
                            "role-menu-label"
                        }
                        onClick={()=>setActiveMenu("Roles")}
                    >
                        <span>Roles</span>
                    </div>

                </div>

                {/* CONTENT */}

                <div className='home-content'>

                    {
                        activeMenu === "Roles"
                        ?
                        renderRolesPage()
                        :
                        <h2>{activeMenu}</h2>
                    }

                </div>

            </div>

            {/* FOOTER */}

            <div className='home-footer'>

                Copyright © 2026. All rights reserved.

            </div>

            <ProgressBar isProgress={isProgress}/>

        </div>
    );
}

export default Home;