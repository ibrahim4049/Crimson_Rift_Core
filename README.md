<p align="center">
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0D1117,50:6E0D1F,100:FF1E42&height=180&section=header&text=CrimsonCore&fontSize=50&fontColor=FFFFFF&fontAlignY=38&desc=Lobby%20%26%20GUI%20%E2%80%A2%20Ranks%20%26%20Permissions%20%E2%80%A2%20Server%20Automation&descSize=16&descColor=FFD6DC&descAlignY=60&animation=fadeIn" alt="CrimsonCore Banner" width="100%" />
</p>

<p align="center">
<img src="https://img.shields.io/badge/Version-1.0.0-FF1E42?style=for-the-badge" alt="Version 1.0.0" />
<img src="https://img.shields.io/badge/Paper-1.21%2B-FF6B35?style=for-the-badge" alt="Paper 1.21+" />
<img src="https://img.shields.io/badge/Java-21-FFB800?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
<img src="https://img.shields.io/badge/Dependencies-Zero-38D399?style=for-the-badge" alt="Zero Dependencies" />
</p>

<p align="center">
A lightweight, zero-dependency core plugin built from scratch for <b>Crimson Rift</b> (<code>crimsonrift.enderman.cloud</code>).
</p>

<h2>✦ Modules Included</h2>

<ul>
<li>🧭 <b>Lobby &amp; GUI Core</b> — Server Selector compass &amp; GUI menu (<code>/selector</code>, <code>/menu</code>), lobby protection (break/place/PvP/damage/hunger/drop/pickup), custom server MOTD, join/quit messages, and a rotating BossBar.</li>
<li>👑 <b>Ranks &amp; Permissions Core</b> — Lightweight YAML rank groups (<code>ranks.yml</code>) with inheritance, hex prefixes, live <code>PermissionAttachment</code>, TAB list names, and optional chat formatting.</li>
<li>⚙️ <b>Server Automation Core</b> — Scheduled ClearLag entity cleanup with countdown warnings, rotating server announcements, and an async <b>Redeem Queue Poller</b> for <code>crimson-rift.vercel.app</code> rewards.</li>
</ul>

<h2>✦ Commands &amp; Permissions</h2>

<table width="100%">
<thead>
<tr>
<th align="left">Command</th>
<th align="left">Permission</th>
<th align="left">Description</th>
</tr>
</thead>
<tbody>
<tr>
<td><code>/core reload</code></td>
<td><code>crimsoncore.admin</code></td>
<td>Reload config, ranks, automation tasks, and redeem poller.</td>
</tr>
<tr>
<td><code>/core info</code></td>
<td><code>crimsoncore.admin</code></td>
<td>View plugin version, ClearLag countdown, and loaded ranks.</td>
</tr>
<tr>
<td><code>/selector</code> (<code>/menu</code>, <code>/modes</code>)</td>
<td><code>crimsoncore.selector</code></td>
<td>Open the Crimson Rift Server Selector GUI menu.</td>
</tr>
<tr>
<td><code>/rank set &lt;player&gt; &lt;rank&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>Assign a rank to a player and apply permissions live.</td>
</tr>
<tr>
<td><code>/rank create &lt;name&gt; &lt;prefix&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>Create a new rank group with a hex color prefix.</td>
</tr>
<tr>
<td><code>/rank del &lt;name&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>Delete an existing rank group.</td>
</tr>
<tr>
<td><code>/rank addperm &lt;rank&gt; &lt;perm&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>Add a permission node to a rank group.</td>
</tr>
<tr>
<td><code>/rank delperm &lt;rank&gt; &lt;perm&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>Remove a permission node from a rank group.</td>
</tr>
<tr>
<td><code>/rank list</code> / <code>/rank info &lt;player&gt;</code></td>
<td><code>crimsoncore.rank</code></td>
<td>List all ranks or inspect a player's current rank.</td>
</tr>
<tr>
<td><code>/clearlag</code> / <code>/clearlag run</code></td>
<td><code>crimsoncore.clearlag</code></td>
<td>Check the next cleanup timer or trigger ClearLag immediately.</td>
</tr>
<tr>
<td><code>/announce &lt;message&gt;</code></td>
<td><code>crimsoncore.announce</code></td>
<td>Broadcast a branded Crimson Rift announcement.</td>
</tr>
</tbody>
</table>

<h2>✦ Ranks Hierarchy (<code>ranks.yml</code>)</h2>

<table width="100%">
<thead>
<tr>
<th align="left">Group Name (ID)</th>
<th align="left">Display Name</th>
<th align="left">Weight</th>
<th align="left">Type</th>
<th align="left">Color</th>
</tr>
</thead>
<tbody>
<tr>
<td><code>owner</code></td>
<td><b>Owner</b></td>
<td>100</td>
<td>Staff</td>
<td><code>#FF1E42</code></td>
</tr>
<tr>
<td><code>admin</code></td>
<td><b>Admin</b></td>
<td>90</td>
<td>Staff</td>
<td><code>#FF6B35</code></td>
</tr>
<tr>
<td><code>riftlord</code></td>
<td><b>Riftlord</b></td>
<td>30</td>
<td>Player / Top Temp Rank</td>
<td><code>#FFB800</code></td>
</tr>
<tr>
<td><code>crimson</code></td>
<td><b>Crimson</b></td>
<td>20</td>
<td>Player / Mid Temp Rank</td>
<td><code>#FF1E42</code></td>
</tr>
<tr>
<td><code>ember</code></td>
<td><b>Ember</b></td>
<td>10</td>
<td>Player / Starter Temp Rank</td>
<td><code>#FF6B35</code></td>
</tr>
<tr>
<td><code>default</code></td>
<td><b>(Drifter)</b></td>
<td>1</td>
<td>Normal Player</td>
<td><code>#A0A0B0</code></td>
</tr>
</tbody>
</table>

<h2>✦ Build via GitHub Actions</h2>

<ol>
<li>Upload all project files (including <code>pom.xml</code> and <code>.github/workflows/build.yml</code>) to the root of your standalone repository.</li>
<li>Open the <b>Actions</b> tab and wait for <b>Build CrimsonCore</b> to finish.</li>
<li>Download the compiled <b><code>CrimsonCore-1.0.0.jar</code></b> artifact.</li>
<li>Place the JAR into your server's <code>plugins/</code> folder and restart.</li>
</ol>

<h2>✦ Redeem Queue Poller Setup</h2>

<p>The async poller is <b>disabled by default</b>. To connect it to your web store or daily redeem endpoint, edit <code>plugins/CrimsonCore/config.yml</code>:</p>

<pre><code>redeem-poller:
enabled: true
poll-interval-seconds: 30
endpoint-url: "https://crimson-rift.vercel.app/api/queue"
secret-token: "YOUR_SECRET_TOKEN"
</code></pre>

<p>The endpoint should return JSON entries containing <code>"command": "..."</code>, which are executed safely on the main server thread via console.</p>

<p align="center">
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:FF1E42,50:6E0D1F,100:0D1117&height=100&section=footer" alt="CrimsonCore Footer" width="100%" />
</p>
