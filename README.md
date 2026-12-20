<p align="center">
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0D1117,45:5E0B1A,100:FF1E42&height=210&section=header&text=CrimsonCore&fontSize=58&fontColor=FFFFFF&fontAlignY=38&desc=Core%20Engine%20for%20Crimson%20Rift%20%E2%80%A2%20Paper%201.21%2B&descSize=18&descColor=FFD6DC&descAlignY=60&animation=fadeIn" alt="CrimsonCore Header" width="100%" />
</p>

<p align="center">
<img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&weight=700&size=19&duration=2800&pause=900&color=FF1E42&center=true&vCenter=true&width=680&lines=%E2%9C%A6+Lobby+%26+Server+Selector+GUI+Core;%E2%9C%A6+Lightweight+Ranks+%26+Permissions+Engine;%E2%9C%A6+ClearLag+%E2%80%A2+BossBar+%E2%80%A2+Redeem+Queue+Poller;%E2%9C%A6+Zero+Dependencies+%E2%80%A2+Built+for+Crimson+Rift" alt="Typing Animation" />
</p>

<p align="center">
<img src="https://img.shields.io/badge/VERSION-1.0.0-FF1E42?style=for-the-badge&logo=semanticrelease&logoColor=white" alt="Version" />
<img src="https://img.shields.io/badge/PAPER-1.21%2B-FF6B35?style=for-the-badge&logo=minecraft&logoColor=white" alt="Paper 1.21+" />
<img src="https://img.shields.io/badge/JAVA-21-FFB800?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
<img src="https://img.shields.io/badge/DEPENDENCIES-ZERO-38D399?style=for-the-badge&logo=checkmarx&logoColor=white" alt="Zero Dependencies" />
</p>

<p align="center">
<a href="https://crimson-rift.vercel.app/"><img src="https://img.shields.io/badge/LIVE_WEBSITE-crimson--rift.vercel.app-0D1117?style=flat-square&logo=vercel&logoColor=FF1E42" alt="Website" /></a>
<a href="https://crimson-rift.vercel.app/store"><img src="https://img.shields.io/badge/WEB_STORE-bKash_%E2%80%A2_Nagad_%E2%80%A2_Card_%E2%80%A2_PayPal-0D1117?style=flat-square&logo=shopify&logoColor=38D399" alt="Store" /></a>
<img src="https://img.shields.io/badge/SERVER_IP-crimsonrift.enderman.cloud-0D1117?style=flat-square&logo=serverfault&logoColor=FFB800" alt="Server IP" />
</p>

<h2>✦ Core Architecture</h2>

<table width="100%">
<thead>
<tr>
<th width="33%" align="center">🧭 Lobby &amp; GUI Core</th>
<th width="33%" align="center">👑 Ranks &amp; Permissions</th>
<th width="33%" align="center">⚙️ Server Automation</th>
</tr>
</thead>
<tbody>
<tr>
<td valign="top">
• Server Selector Compass &amp; GUI (<code>/selector</code>)<br/>
• Full Lobby Protection (break, place, PvP, damage, hunger, drop/pickup)<br/>
• Custom HEX Server List MOTD<br/>
• Branded Join / Quit Messages<br/>
• Rotating Red BossBar Ticker
</td>
<td valign="top">
• Lightweight YAML Groups (<code>ranks.yml</code>)<br/>
• Automatic Rank Inheritance<br/>
• Live <code>PermissionAttachment</code> Updates<br/>
• HEX Prefix in TAB List<br/>
• Optional Built-in Chat Formatter
</td>
<td valign="top">
• Scheduled ClearLag Cleanup (<code>/clearlag</code>)<br/>
• Countdown Warnings (60s / 10s / 3s)<br/>
• Named-Mob &amp; Villager Safe Filter<br/>
• Auto-Announcements Broadcaster<br/>
• Async <b>Redeem Queue Poller</b>
</td>
</tr>
</tbody>
</table>

<h2>✦ Ranks Hierarchy (<code>ranks.yml</code>)</h2>

<table width="100%">
<thead>
<tr>
<th align="left">Badge</th>
<th align="left">Group ID</th>
<th align="left">Display Name</th>
<th align="center">Weight</th>
<th align="left">Type</th>
</tr>
</thead>
<tbody>
<tr>
<td><img src="https://img.shields.io/badge/OWNER-STAFF-FF1E42?style=for-the-badge" alt="Owner" /></td>
<td><code>owner</code></td>
<td><b>Owner</b></td>
<td align="center"><b>100</b></td>
<td>Staff • Full Access</td>
</tr>
<tr>
<td><img src="https://img.shields.io/badge/ADMIN-STAFF-FF6B35?style=for-the-badge" alt="Admin" /></td>
<td><code>admin</code></td>
<td><b>Admin</b></td>
<td align="center"><b>90</b></td>
<td>Staff • Management</td>
</tr>
<tr>
<td><img src="https://img.shields.io/badge/RIFTLORD-TOP_TEMP-FFB800?style=for-the-badge" alt="Riftlord" /></td>
<td><code>riftlord</code></td>
<td><b>Riftlord</b></td>
<td align="center"><b>30</b></td>
<td>Player / Top Temp Rank</td>
</tr>
<tr>
<td><img src="https://img.shields.io/badge/CRIMSON-MID_TEMP-FF1E42?style=flat-square" alt="Crimson" /></td>
<td><code>crimson</code></td>
<td><b>Crimson</b></td>
<td align="center"><b>20</b></td>
<td>Player / Mid Temp Rank</td>
</tr>
<tr>
<td><img src="https://img.shields.io/badge/EMBER-STARTER_TEMP-FF6B35?style=flat-square" alt="Ember" /></td>
<td><code>ember</code></td>
<td><b>Ember</b></td>
<td align="center"><b>10</b></td>
<td>Player / Starter Temp Rank</td>
</tr>
<tr>
<td><img src="https://img.shields.io/badge/DRIFTER-DEFAULT-A0A0B0?style=flat-square" alt="Drifter" /></td>
<td><code>default</code></td>
<td><b>(Drifter)</b></td>
<td align="center"><b>1</b></td>
<td>Normal Player</td>
</tr>
</tbody>
</table>

<h2>✦ Commands &amp; Permissions</h2>

<table width="100%">
<thead>
<tr>
<th align="left">Command</th>
<th align="left">Aliases</th>
<th align="left">Permission</th>
<th align="left">Description</th>
</tr>
</thead>
<tbody>
<tr>
<td><code>/core reload</code></td>
<td>—</td>
<td><code>crimsoncore.admin</code></td>
<td>Reload config, ranks, tasks &amp; redeem poller</td>
</tr>
<tr>
<td><code>/core info</code></td>
<td>—</td>
<td><code>crimsoncore.admin</code></td>
<td>Show version, ClearLag timer &amp; loaded ranks</td>
</tr>
<tr>
<td><code>/selector</code></td>
<td><code>/menu</code>, <code>/modes</code></td>
<td><code>crimsoncore.selector</code></td>
<td>Open the Server Selector GUI menu</td>
</tr>
<tr>
<td><code>/rank set &lt;player&gt; &lt;rank&gt;</code></td>
<td>—</td>
<td><code>crimsoncore.rank</code></td>
<td>Assign a rank live to any player</td>
</tr>
<tr>
<td><code>/rank create &lt;name&gt; &lt;prefix&gt;</code></td>
<td>—</td>
<td><code>crimsoncore.rank</code></td>
<td>Create a new rank group with HEX prefix</td>
</tr>
<tr>
<td><code>/rank addperm / delperm</code></td>
<td>—</td>
<td><code>crimsoncore.rank</code></td>
<td>Add or remove permission nodes live</td>
</tr>
<tr>
<td><code>/rank list / info / del</code></td>
<td>—</td>
<td><code>crimsoncore.rank</code></td>
<td>List ranks, inspect player, or delete rank</td>
</tr>
<tr>
<td><code>/clearlag [run]</code></td>
<td><code>/cl</code>, <code>/lagg</code></td>
<td><code>crimsoncore.clearlag</code></td>
<td>Check timer or run entity cleanup now</td>
</tr>
<tr>
<td><code>/announce &lt;message&gt;</code></td>
<td><code>/ann</code></td>
<td><code>crimsoncore.announce</code></td>
<td>Broadcast a branded server announcement</td>
</tr>
</tbody>
</table>

<details>
<summary><b>🚀 Build &amp; Installation (GitHub Actions)</b></summary>




<ol>
<li>Upload all project files (including <code>pom.xml</code> and <code>.github/workflows/build.yml</code>) to the root of your repository.</li>
<li>Open the <b>Actions</b> tab and wait for <b>Build CrimsonCore</b> to finish with a green checkmark.</li>
<li>Download the compiled <b><code>CrimsonCore-1.0.0.jar</code></b> artifact.</li>
<li>Upload it to your server's <code>plugins/</code> folder and restart your Paper 1.21+ server.</li>
</ol>
</details>

<details>
<summary><b>🎁 Redeem Queue Poller Setup (Optional)</b></summary>




<p>The async poller is <b>disabled by default</b>. To auto-deliver store and daily redeem rewards from <code>crimson-rift.vercel.app</code>, enable it in <code>plugins/CrimsonCore/config.yml</code>:</p>
<pre><code>redeem-poller:
enabled: true
poll-interval-seconds: 30
endpoint-url: "https://crimson-rift.vercel.app/api/queue"
secret-token: "YOUR_SECRET_TOKEN"</code></pre>
<p>Expected JSON entries contain <code>"command": "..."</code>, executed safely on the main server thread via console.</p>
</details>

<h2>✦ Crimson Rift Ecosystem</h2>

<p align="center">
<a href="https://github.com/ibrahim4049/Crimson_Rift_Auth"><img src="https://img.shields.io/badge/CrimsonAuth-Login_Security-FF1E42?style=for-the-badge&logo=github&logoColor=white" alt="CrimsonAuth" /></a>
<a href="https://github.com/ibrahim4049/Crimson_Rift_Gear"><img src="https://img.shields.io/badge/CrimsonGear-Custom_Abilities-FF6B35?style=for-the-badge&logo=github&logoColor=white" alt="CrimsonGear" /></a>
<a href="https://github.com/ibrahim4049/Crimson_Rift"><img src="https://img.shields.io/badge/Crimson_Rift-Next.js_Web_Store-38D399?style=for-the-badge&logo=vercel&logoColor=white" alt="Crimson Rift Web" /></a>
</p>

<p align="center">
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:FF1E42,55:5E0B1A,100:0D1117&height=120&section=footer&text=Built%20for%20Crimson%20Rift%20%E2%80%A2%20by%20ibrahim4049&fontSize=15&fontColor=FFD6DC&fontAlignY=68" alt="CrimsonCore Footer" width="100%" />
</p>
