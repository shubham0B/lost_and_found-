import { useMemo, useState, type FormEvent, type ReactNode } from "react";

type Page =
  | "login"
  | "register"
  | "dashboard"
  | "lost"
  | "found"
  | "search"
  | "details"
  | "claim"
  | "reports"
  | "claims"
  | "admin"
  | "manage-items"
  | "manage-claims"
  | "students"
  | "profile";

type IconName =
  | "grid"
  | "plus"
  | "search"
  | "file"
  | "shield"
  | "user"
  | "settings"
  | "logout"
  | "bell"
  | "chevron"
  | "box"
  | "check"
  | "clock"
  | "eye"
  | "edit"
  | "trash"
  | "upload"
  | "pin"
  | "calendar"
  | "arrow"
  | "users"
  | "chart"
  | "lock"
  | "mail"
  | "phone"
  | "filter"
  | "more"
  | "alert"
  | "image"
  | "menu";

const paths: Record<IconName, ReactNode> = {
  grid: (
    <>
      <rect x="3" y="3" width="7" height="7" rx="2" />
      <rect x="14" y="3" width="7" height="7" rx="2" />
      <rect x="3" y="14" width="7" height="7" rx="2" />
      <rect x="14" y="14" width="7" height="7" rx="2" />
    </>
  ),
  plus: (
    <>
      <path d="M12 5v14M5 12h14" />
    </>
  ),
  search: (
    <>
      <circle cx="11" cy="11" r="7" />
      <path d="m20 20-4-4" />
    </>
  ),
  file: (
    <>
      <path d="M6 3h9l3 3v15H6z" />
      <path d="M14 3v5h5M9 13h6M9 17h6" />
    </>
  ),
  shield: (
    <>
      <path d="M12 3 4.5 6v5c0 4.8 3.2 8.4 7.5 10 4.3-1.6 7.5-5.2 7.5-10V6z" />
      <path d="m9 12 2 2 4-4" />
    </>
  ),
  user: (
    <>
      <circle cx="12" cy="8" r="4" />
      <path d="M4 21c.7-4.2 3.4-6 8-6s7.3 1.8 8 6" />
    </>
  ),
  settings: (
    <>
      <circle cx="12" cy="12" r="3" />
      <path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1-2.8 2.8-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.6v.2h-4V21a1.7 1.7 0 0 0-1-1.6 1.7 1.7 0 0 0-1.9.3l-.1.1L4.2 17l.1-.1a1.7 1.7 0 0 0 .3-1.9A1.7 1.7 0 0 0 3 14H2.8v-4H3a1.7 1.7 0 0 0 1.6-1 1.7 1.7 0 0 0-.3-1.9L4.2 7 7 4.2l.1.1a1.7 1.7 0 0 0 1.9.3A1.7 1.7 0 0 0 10 3V2.8h4V3a1.7 1.7 0 0 0 1 1.6 1.7 1.7 0 0 0 1.9-.3l.1-.1L19.8 7l-.1.1a1.7 1.7 0 0 0-.3 1.9 1.7 1.7 0 0 0 1.6 1h.2v4H21a1.7 1.7 0 0 0-1.6 1Z" />
    </>
  ),
  logout: (
    <>
      <path d="M10 4H5v16h5M14 8l4 4-4 4M18 12H9" />
    </>
  ),
  bell: (
    <>
      <path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4" />
    </>
  ),
  chevron: <path d="m9 18 6-6-6-6" />,
  box: (
    <>
      <path d="m4 7 8-4 8 4-8 4zM4 7v10l8 4 8-4V7M12 11v10" />
    </>
  ),
  check: <path d="m5 12 4 4L19 6" />,
  clock: (
    <>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7v5l3 2" />
    </>
  ),
  eye: (
    <>
      <path d="M2.5 12s3.5-6 9.5-6 9.5 6 9.5 6-3.5 6-9.5 6-9.5-6-9.5-6Z" />
      <circle cx="12" cy="12" r="2.5" />
    </>
  ),
  edit: (
    <>
      <path d="m14 5 5 5L9 20H4v-5zM13 6l5 5" />
    </>
  ),
  trash: (
    <>
      <path d="M4 7h16M9 7V4h6v3M7 7l1 14h8l1-14M10 11v6M14 11v6" />
    </>
  ),
  upload: (
    <>
      <path d="M12 16V4M8 8l4-4 4 4M5 14v6h14v-6" />
    </>
  ),
  pin: (
    <>
      <path d="M19 10c0 5-7 11-7 11S5 15 5 10a7 7 0 1 1 14 0Z" />
      <circle cx="12" cy="10" r="2" />
    </>
  ),
  calendar: (
    <>
      <rect x="3" y="5" width="18" height="16" rx="2" />
      <path d="M7 3v4M17 3v4M3 10h18" />
    </>
  ),
  arrow: <path d="m15 18-6-6 6-6" />,
  users: (
    <>
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2M9 11a4 4 0 1 0 0-8M22 21v-2a4 4 0 0 0-3-3.6M16 3.4a4 4 0 0 1 0 7.3" />
    </>
  ),
  chart: (
    <>
      <path d="M4 20V10M10 20V4M16 20v-7M22 20H2" />
    </>
  ),
  lock: (
    <>
      <rect x="4" y="10" width="16" height="11" rx="2" />
      <path d="M8 10V7a4 4 0 0 1 8 0v3" />
    </>
  ),
  mail: (
    <>
      <rect x="3" y="5" width="18" height="14" rx="2" />
      <path d="m3 7 9 6 9-6" />
    </>
  ),
  phone: (
    <>
      <path d="M7 3H4a1 1 0 0 0-1 1c0 9.4 7.6 17 17 17a1 1 0 0 0 1-1v-3l-4-2-2 2c-3.5-1.5-6.5-4.5-8-8l2-2z" />
    </>
  ),
  filter: <path d="M4 5h16l-6 7v6l-4 2v-8z" />,
  more: (
    <>
      <circle cx="5" cy="12" r="1" />
      <circle cx="12" cy="12" r="1" />
      <circle cx="19" cy="12" r="1" />
    </>
  ),
  alert: (
    <>
      <path d="M12 3 2.5 20h19z" />
      <path d="M12 9v4M12 17h.01" />
    </>
  ),
  image: (
    <>
      <rect x="3" y="4" width="18" height="16" rx="2" />
      <circle cx="9" cy="10" r="2" />
      <path d="m21 15-4-4L7 20" />
    </>
  ),
  menu: <path d="M4 7h16M4 12h16M4 17h16" />,
};

function Icon({ name, size = 18 }: { name: IconName; size?: number }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden
    >
      {paths[name]}
    </svg>
  );
}

const imgs = {
  bag: "https://images.unsplash.com/photo-1568247067952-eab2ce84a349?auto=format&fit=crop&w=900&q=82",
  phone:
    "https://images.unsplash.com/photo-1536588975365-208954f69347?auto=format&fit=crop&w=900&q=82",
  headphones:
    "https://images.unsplash.com/photo-1558365916-848463c5d803?auto=format&fit=crop&w=900&q=82",
  bottle:
    "https://images.unsplash.com/photo-1568218592361-5b70ed2ea659?auto=format&fit=crop&w=900&q=82",
  desk: "https://images.unsplash.com/photo-1548611716-f156c633d514?auto=format&fit=crop&w=1200&q=82",
};

const items = [
  {
    id: "FI-1042",
    name: "Black Canvas Backpack",
    category: "Bags",
    type: "Found",
    location: "Central Library · 2nd floor",
    date: "18 Mar 2025",
    status: "Unclaimed",
    image: imgs.bag,
  },
  {
    id: "FI-1038",
    name: "Black Smartphone",
    category: "Electronics",
    type: "Lost",
    location: "Science Block · Lab 4",
    date: "17 Mar 2025",
    status: "Searching",
    image: imgs.phone,
  },
  {
    id: "FI-1034",
    name: "Wireless Headphones",
    category: "Electronics",
    type: "Found",
    location: "Student Center",
    date: "15 Mar 2025",
    status: "Claim pending",
    image: imgs.headphones,
  },
  {
    id: "FI-1029",
    name: "Steel Water Bottle",
    category: "Accessories",
    type: "Found",
    location: "Sports Complex",
    date: "14 Mar 2025",
    status: "Unclaimed",
    image: imgs.bottle,
  },
  {
    id: "FI-1026",
    name: "Laptop Sleeve",
    category: "Bags",
    type: "Lost",
    location: "Lecture Hall A",
    date: "13 Mar 2025",
    status: "Searching",
    image: imgs.desk,
  },
  {
    id: "FI-1021",
    name: "Reading Glasses",
    category: "Accessories",
    type: "Lost",
    location: "Cafeteria",
    date: "12 Mar 2025",
    status: "Matched",
    image: imgs.desk,
  },
];

const studentNav: { label: string; page: Page; icon: IconName }[] = [
  { label: "Dashboard", page: "dashboard", icon: "grid" },
  { label: "Report Lost Item", page: "lost", icon: "plus" },
  { label: "Report Found Item", page: "found", icon: "box" },
  { label: "Search Items", page: "search", icon: "search" },
  { label: "My Reports", page: "reports", icon: "file" },
  { label: "My Claims", page: "claims", icon: "shield" },
];
const adminNav: { label: string; page: Page; icon: IconName }[] = [
  { label: "Dashboard", page: "admin", icon: "grid" },
  { label: "Manage Students", page: "students", icon: "users" },
  { label: "Manage Lost Items", page: "manage-items", icon: "search" },
  { label: "Manage Found Items", page: "manage-items", icon: "box" },
  { label: "Manage Claims", page: "manage-claims", icon: "shield" },
  { label: "Returned Items", page: "manage-items", icon: "check" },
  { label: "Reports & Analytics", page: "admin", icon: "chart" },
];

function Logo({ inverse = false }: { inverse?: boolean }) {
  return (
    <div className={`logo ${inverse ? "inverse" : ""}`}>
      <span className="logo-mark">
        <Icon name="pin" size={20} />
        <i />
      </span>
      <span>
        Find<span>It</span>
      </span>
    </div>
  );
}

function Badge({ children, tone }: { children: ReactNode; tone?: string }) {
  const key = tone || String(children).toLowerCase().replace(" ", "-");
  return <span className={`badge ${key}`}>{children}</span>;
}

function Button({
  children,
  kind = "primary",
  icon,
  onClick,
  type = "button",
  disabled = false,
}: {
  children: ReactNode;
  kind?: string;
  icon?: IconName;
  onClick?: () => void;
  type?: "button" | "submit";
  disabled?: boolean;
}) {
  return (
    <button className={`btn ${kind}`} onClick={onClick} type={type} disabled={disabled}>
      {icon && <Icon name={icon} />} {children}
    </button>
  );
}

function Field({
  label,
  placeholder,
  type = "text",
  required,
  error,
  children,
}: {
  label: string;
  placeholder?: string;
  type?: string;
  required?: boolean;
  error?: string;
  children?: ReactNode;
}) {
  return (
    <label className="field">
      <span>
        {label}
        {required && <b> *</b>}
      </span>
      {children || <input type={type} placeholder={placeholder} />}{" "}
      {error && <small className="error">{error}</small>}
    </label>
  );
}

function Select({ children = "Select option" }: { children?: ReactNode }) {
  return (
    <select defaultValue="">
      <option value="" disabled>
        {children}
      </option>
      <option>Electronics</option>
      <option>Bags</option>
      <option>Accessories</option>
      <option>Documents</option>
    </select>
  );
}

function Auth({ page, go }: { page: Page; go: (p: Page) => void }) {
  const [show, setShow] = useState(false);
  if (page === "register")
    return (
      <div className="auth-page register-page">
        <div className="auth-top">
          <Logo />
          <button onClick={() => go("login")}>
            <Icon name="arrow" /> Back to sign in
          </button>
        </div>
        <div className="register-card">
          <header>
            <span className="eyebrow">STUDENT REGISTRATION</span>
            <h1>Create your FindIt account</h1>
            <p>Join your college community and help belongings find their way home.</p>
          </header>
          <form
            className="form-grid"
            onSubmit={(e) => {
              e.preventDefault();
              go("dashboard");
            }}
          >
            <Field label="Full Name" placeholder="e.g. Ananya Sharma" required />
            <Field label="Student ID" placeholder="e.g. CS2024038" required />
            <Field label="College Email" placeholder="name@college.edu" type="email" required />
            <Field label="Phone Number" placeholder="+91 98765 43210" />
            <Field label="Department" required>
              <Select>Choose department</Select>
            </Field>
            <Field label="Semester" required>
              <Select>Choose semester</Select>
            </Field>
            <Field
              label="Password"
              placeholder="Minimum 8 characters"
              type={show ? "text" : "password"}
              required
            />
            <Field
              label="Confirm Password"
              placeholder="Re-enter password"
              type={show ? "text" : "password"}
              required
            />
            <label className="check-row full">
              <input type="checkbox" onChange={(e) => setShow(e.target.checked)} /> Show passwords
            </label>
            <div className="full">
              <Button type="submit">Create account</Button>
              <p className="terms">
                By registering, you agree to the college <a>Acceptable Use Policy</a>.
              </p>
            </div>
          </form>
        </div>
      </div>
    );

  return (
    <div className="login-page">
      <section className="login-story">
        <Logo inverse />
        <div className="story-copy">
          <span className="glass-label">
            <Icon name="shield" /> CAMPUS-WIDE LOST & FOUND
          </span>
          <h1>
            Lost something?
            <br />
            <em>Find it here.</em>
          </h1>
          <p>
            A trusted space for our college community to report, discover, and return belongings
            safely.
          </p>
          <div className="object-stage">
            <div className="orbit orbit-one" />
            <div className="orbit orbit-two" />
            <div className="float-card fc1">
              <Icon name="box" />
              <span>
                Backpack<small>Found nearby</small>
              </span>
              <b>
                <Icon name="check" size={14} />
              </b>
            </div>
            <div className="float-card fc2">
              <Icon name="phone" />
              <span>
                Smartphone<small>Report matched</small>
              </span>
            </div>
            <div className="float-card fc3">
              <Icon name="search" size={30} />
            </div>
          </div>
        </div>
        <p className="story-foot">Trusted by 4,200+ students across campus</p>
      </section>
      <section className="login-form-wrap">
        <div className="login-form">
          <span className="eyebrow">WELCOME BACK</span>
          <h2>Sign in to FindIt</h2>
          <p>Enter your college credentials to continue.</p>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              go("dashboard");
            }}
          >
            <Field label="College Email" placeholder="you@college.edu" type="email" required />
            <div className="password-wrap">
              <Field
                label="Password"
                placeholder="Enter your password"
                type={show ? "text" : "password"}
                required
              />
              <button type="button" onClick={() => setShow(!show)} aria-label="Show password">
                <Icon name="eye" />
              </button>
            </div>
            <div className="form-meta">
              <label className="check-row">
                <input type="checkbox" /> Remember me
              </label>
              <a>Forgot password?</a>
            </div>
            <Button type="submit">
              Sign in <Icon name="chevron" />
            </Button>
          </form>
          <div className="divider">
            <span>New to FindIt?</span>
          </div>
          <Button kind="outline" onClick={() => go("register")}>
            Create student account
          </Button>
          <button className="admin-link" onClick={() => go("admin")}>
            <Icon name="shield" /> Preview administrator workspace
          </button>
        </div>
      </section>
    </div>
  );
}

function Shell({
  page,
  go,
  role,
  children,
}: {
  page: Page;
  go: (p: Page) => void;
  role: "student" | "admin";
  children: ReactNode;
}) {
  const nav = role === "admin" ? adminNav : studentNav;
  const title =
    nav.find((n) => n.page === page)?.label ||
    (
      { details: "Item Details", claim: "Submit Claim", profile: "Profile & Settings" } as Partial<
        Record<Page, string>
      >
    )[page] ||
    "FindIt";
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Logo />
        <div className="workspace-label">
          {role === "admin" ? "ADMIN WORKSPACE" : "STUDENT WORKSPACE"}
        </div>
        <nav>
          {nav.map((n, i) => (
            <button
              key={`${n.label}-${i}`}
              className={
                page === n.page || (n.page === "dashboard" && page === "details") ? "active" : ""
              }
              onClick={() => go(n.page)}
            >
              <Icon name={n.icon} />
              <span>{n.label}</span>
              {n.label === "Manage Claims" && <b>7</b>}
            </button>
          ))}
        </nav>
        <div className="side-bottom">
          <button className={page === "profile" ? "active" : ""} onClick={() => go("profile")}>
            <Icon name="user" />
            <span>Profile & Settings</span>
          </button>
          <button onClick={() => go("login")}>
            <Icon name="logout" />
            <span>Log out</span>
          </button>
          <div className="help-card">
            <Icon name="shield" />
            <div>
              <strong>Need help?</strong>
              <small>Visit the support desk</small>
            </div>
          </div>
        </div>
      </aside>
      <section className="main-column">
        <header className="topbar">
          <div>
            <h1>{title}</h1>
            <p>{role === "admin" ? "Administrator workspace" : "FindIt · College Community"}</p>
          </div>
          <div className="top-actions">
            <button className="icon-btn">
              <Icon name="bell" />
              <i />
            </button>
            <div className="avatar">{role === "admin" ? "AR" : "AS"}</div>
            <div className="user-meta">
              <strong>{role === "admin" ? "Arjun Rao" : "Ananya Sharma"}</strong>
              <span>{role === "admin" ? "System Administrator" : "Computer Science · Sem 6"}</span>
            </div>
            <Icon name="chevron" size={15} />
          </div>
        </header>
        <main className="content">{children}</main>
      </section>
    </div>
  );
}

function Stat({
  label,
  value,
  icon,
  tone,
  trend,
}: {
  label: string;
  value: string;
  icon: IconName;
  tone: string;
  trend?: string;
}) {
  return (
    <div className="stat-card">
      <span className={`stat-icon ${tone}`}>
        <Icon name={icon} />
      </span>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
        {trend && <small>{trend}</small>}
      </div>
    </div>
  );
}

function Dashboard({ go }: { go: (p: Page) => void }) {
  return (
    <div className="page">
      <section className="welcome">
        <div>
          <span className="eyebrow">TUESDAY, 18 MARCH</span>
          <h2>Welcome back, Ananya!</h2>
          <p>Manage your lost and found reports in one place.</p>
        </div>
        <Button icon="plus" onClick={() => go("lost")}>
          Create new report
        </Button>
      </section>
      <div className="stats-grid four">
        <Stat label="Total Lost Items" value="12" icon="search" tone="blue" trend="+2 this month" />
        <Stat label="Total Found Items" value="8" icon="box" tone="violet" trend="+3 this month" />
        <Stat label="Pending Claims" value="3" icon="clock" tone="amber" trend="Needs attention" />
        <Stat
          label="Successfully Returned"
          value="17"
          icon="check"
          tone="green"
          trend="89% success rate"
        />
      </div>
      <section>
        <div className="section-head">
          <div>
            <h3>What would you like to do?</h3>
            <p>Take a quick action to get started</p>
          </div>
        </div>
        <div className="quick-grid">
          <Quick
            title="Report a lost item"
            text="Tell the community what you're looking for."
            icon="search"
            tone="blue"
            onClick={() => go("lost")}
          />
          <Quick
            title="Report a found item"
            text="Help return something you've discovered."
            icon="box"
            tone="green"
            onClick={() => go("found")}
          />
          <Quick
            title="Search all items"
            text="Browse reports from across campus."
            icon="grid"
            tone="violet"
            onClick={() => go("search")}
          />
        </div>
      </section>
      <div className="dashboard-grid">
        <section className="panel activity-panel">
          <div className="section-head">
            <div>
              <h3>Recent activity</h3>
              <p>Your latest reports and claims</p>
            </div>
            <button className="text-btn" onClick={() => go("reports")}>
              View all <Icon name="chevron" />
            </button>
          </div>
          <ReportTable compact go={go} />
        </section>
        <section className="panel chart-panel">
          <div className="section-head">
            <div>
              <h3>Report overview</h3>
              <p>Last 6 months</p>
            </div>
            <button className="more-btn">
              <Icon name="more" />
            </button>
          </div>
          <BarChart />
          <div className="chart-legend">
            <span>
              <i className="lost" />
              Lost items
            </span>
            <span>
              <i className="found" />
              Found items
            </span>
          </div>
        </section>
      </div>
    </div>
  );
}

function Quick({
  title,
  text,
  icon,
  tone,
  onClick,
}: {
  title: string;
  text: string;
  icon: IconName;
  tone: string;
  onClick: () => void;
}) {
  return (
    <button className="quick-card" onClick={onClick}>
      <span className={`quick-icon ${tone}`}>
        <Icon name={icon} size={22} />
      </span>
      <span>
        <strong>{title}</strong>
        <small>{text}</small>
      </span>
      <i>
        <Icon name="chevron" />
      </i>
    </button>
  );
}

function BarChart() {
  const bars = [
    [32, 44],
    [45, 31],
    [38, 51],
    [58, 46],
    [49, 64],
    [68, 59],
  ];
  return (
    <div className="bar-chart">
      <div className="grid-lines">
        <i />
        <i />
        <i />
        <i />
      </div>
      {bars.map((b, i) => (
        <div className="bar-group" key={i}>
          <div>
            <i className="lost" style={{ height: b[0] }} />
            <i className="found" style={{ height: b[1] }} />
          </div>
          <span>{["Oct", "Nov", "Dec", "Jan", "Feb", "Mar"][i]}</span>
        </div>
      ))}
    </div>
  );
}

function ReportForm({ type, go }: { type: "Lost" | "Found"; go: (p: Page) => void }) {
  const [file, setFile] = useState(false);
  const [sent, setSent] = useState(false);
  const submit = (e: FormEvent) => {
    e.preventDefault();
    setSent(true);
    setTimeout(() => go("reports"), 1200);
  };
  return (
    <div className="page narrow">
      <div className="page-intro">
        <button className="back-btn" onClick={() => go("dashboard")}>
          <Icon name="arrow" />
        </button>
        <div>
          <span className="eyebrow">{type.toUpperCase()} ITEM REPORT</span>
          <h2>{type === "Lost" ? "Tell us what you lost" : "I found something!"}</h2>
          <p>
            {type === "Lost"
              ? "The more detail you provide, the better the chances of finding it."
              : "Share the details so we can help return it to its owner."}
          </p>
        </div>
      </div>
      {type === "Found" && (
        <div className="notice">
          <Icon name="shield" />
          <div>
            <strong>Protect the owner's privacy</strong>
            <p>
              Don't reveal serial numbers, unique markings, or other identifying details. We'll use
              them to verify the rightful owner.
            </p>
          </div>
        </div>
      )}
      <form className="report-form panel" onSubmit={submit}>
        <section>
          <h3>Item information</h3>
          <p>Provide the basic details about the item.</p>
          <div className="form-grid">
            <Field label="Item Name" placeholder="e.g. Black leather wallet" required />
            <Field label="Category" required>
              <Select>Choose a category</Select>
            </Field>
            <Field label={`${type} Date`} type="date" required />
            <Field label={`${type} Location`} placeholder="e.g. Central Library" required />
            <div className="full">
              <Field label="Description" required>
                <textarea
                  placeholder="Describe the item, its color, brand, and any helpful non-sensitive details..."
                  rows={6}
                />
              </Field>
              <span className="char-count">0 / 500</span>
            </div>
          </div>
        </section>
        <section className="upload-section">
          <h3>Item photograph</h3>
          <p>Add a clear image to improve matching accuracy.</p>
          <button
            type="button"
            className={`uploader ${file ? "has-file" : ""}`}
            onClick={() => setFile(!file)}
          >
            {file ? (
              <>
                <img src={type === "Lost" ? imgs.phone : imgs.bag} alt="Item preview" />
                <span className="image-overlay">
                  <Icon name="edit" /> Change image
                </span>
              </>
            ) : (
              <>
                <span>
                  <Icon name="upload" size={25} />
                </span>
                <strong>Drop an image here or browse</strong>
                <small>PNG, JPG or WEBP · up to 5 MB</small>
              </>
            )}
          </button>
          <div className="upload-tip">
            <Icon name="image" />
            <p>
              <strong>Photo tip</strong> Place the item on a plain surface in good lighting.
            </p>
          </div>
        </section>
        <footer className="form-footer">
          <Button kind="secondary" onClick={() => go("dashboard")}>
            Cancel
          </Button>
          <Button type="submit" icon={sent ? "check" : type === "Lost" ? "search" : "box"}>
            {sent ? "Report submitted" : `Submit ${type.toLowerCase()} report`}
          </Button>
        </footer>
      </form>
    </div>
  );
}

function SearchPage({
  go,
  select,
}: {
  go: (p: Page) => void;
  select: (i: (typeof items)[0]) => void;
}) {
  const [query, setQuery] = useState("");
  const [type, setType] = useState("All");
  const filtered = useMemo(
    () =>
      items.filter(
        (i) =>
          (type === "All" || i.type === type) && i.name.toLowerCase().includes(query.toLowerCase()),
      ),
    [query, type],
  );
  return (
    <div className="page">
      <section className="search-hero">
        <span className="eyebrow">CAMPUS ITEM DIRECTORY</span>
        <h2>Find your missing item</h2>
        <p>Search verified lost and found reports from across campus.</p>
        <div className="hero-search">
          <Icon name="search" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search by item name, category, or keyword..."
          />
          <Button>Search items</Button>
        </div>
      </section>
      <div className="filter-row">
        <div className="tabs">
          {["All", "Lost", "Found"].map((t) => (
            <button className={type === t ? "active" : ""} onClick={() => setType(t)} key={t}>
              {t} items
            </button>
          ))}
        </div>
        <div className="filter-buttons">
          <button>
            <Icon name="filter" /> Category <Icon name="chevron" />
          </button>
          <button>
            <Icon name="pin" /> Location <Icon name="chevron" />
          </button>
          <button>
            <Icon name="calendar" /> Date <Icon name="chevron" />
          </button>
        </div>
      </div>
      <div className="results-head">
        <p>
          <strong>{filtered.length} items</strong> found across campus
        </p>
        <select>
          <option>Most recent</option>
          <option>Oldest first</option>
        </select>
      </div>
      {filtered.length ? (
        <div className="item-grid">
          {filtered.map((item) => (
            <article className="item-card" key={item.id}>
              <div className="item-image">
                <img src={item.image} alt={item.name} />
                <Badge>{item.type}</Badge>
                <button aria-label="Save item">
                  <Icon name="shield" />
                </button>
              </div>
              <div className="item-body">
                <div className="item-category">
                  {item.category}
                  <span>{item.id}</span>
                </div>
                <h3>{item.name}</h3>
                <p>
                  <Icon name="pin" />
                  {item.location}
                </p>
                <p>
                  <Icon name="calendar" />
                  {item.date}
                </p>
                <Button
                  kind="outline"
                  onClick={() => {
                    select(item);
                    go("details");
                  }}
                >
                  View details
                </Button>
              </div>
            </article>
          ))}
        </div>
      ) : (
        <div className="empty-state">
          <span>
            <Icon name="search" size={30} />
          </span>
          <h3>No matching items found</h3>
          <p>Try a broader search or remove some filters.</p>
          <Button
            kind="outline"
            onClick={() => {
              setQuery("");
              setType("All");
            }}
          >
            Clear filters
          </Button>
        </div>
      )}
    </div>
  );
}

function Details({ item, go }: { item: (typeof items)[0]; go: (p: Page) => void }) {
  return (
    <div className="page narrow">
      <button className="inline-back" onClick={() => go("search")}>
        <Icon name="arrow" /> Back to search results
      </button>
      <div className="details-layout">
        <section className="gallery">
          <div className="main-image">
            <img src={item.image} alt={item.name} />
            <span>Photo submitted by reporter</span>
          </div>
          <div className="thumbs">
            <button className="active">
              <img src={item.image} alt="Item view 1" />
            </button>
            <button>
              <img src={imgs.desk} alt="Item view 2" />
            </button>
            <button className="placeholder">
              <Icon name="image" />
              <small>1 more</small>
            </button>
          </div>
        </section>
        <section className="details-card">
          <div className="details-title">
            <Badge>{item.type}</Badge>
            <Badge tone="neutral">{item.status}</Badge>
            <h2>{item.name}</h2>
            <p>Report {item.id}</p>
          </div>
          <div className="info-grid">
            <Info icon="box" label="Category" value={item.category} />
            <Info icon="calendar" label={`${item.type} on`} value={item.date} />
            <Info icon="pin" label="Location" value={item.location} />
            <Info icon="clock" label="Reported" value="2 days ago" />
          </div>
          <div className="description">
            <h3>Description</h3>
            <p>
              Black everyday item in good condition. Found unattended near the study area during the
              afternoon. It has been secured with the campus support desk.
            </p>
          </div>
          <div className="privacy-strip">
            <Icon name="shield" />
            <p>
              Reporter contact details are kept private. Communication is managed securely by
              FindIt.
            </p>
          </div>
          {item.type === "Found" ? (
            <Button icon="shield" onClick={() => go("claim")}>
              Claim this item
            </Button>
          ) : (
            <Button kind="secondary" disabled>
              Awaiting a potential match
            </Button>
          )}
        </section>
      </div>
    </div>
  );
}

function Info({ icon, label, value }: { icon: IconName; label: string; value: string }) {
  return (
    <div className="info">
      <span>
        <Icon name={icon} />
      </span>
      <div>
        <small>{label}</small>
        <strong>{value}</strong>
      </div>
    </div>
  );
}

function ClaimForm({ item, go }: { item: (typeof items)[0]; go: (p: Page) => void }) {
  const [sent, setSent] = useState(false);
  return (
    <div className="page narrow">
      <div className="page-intro">
        <button className="back-btn" onClick={() => go("details")}>
          <Icon name="arrow" />
        </button>
        <div>
          <span className="eyebrow">OWNERSHIP VERIFICATION</span>
          <h2>Submit an ownership claim</h2>
          <p>Share details only the true owner would know.</p>
        </div>
      </div>
      <div className="claim-layout">
        <aside className="claim-summary panel">
          <h3>Selected item</h3>
          <img src={item.image} alt={item.name} />
          <Badge>{item.type}</Badge>
          <h2>{item.name}</h2>
          <p>
            <Icon name="pin" />
            {item.location}
          </p>
          <small>Report ID · {item.id}</small>
        </aside>
        <form
          className="panel claim-form"
          onSubmit={(e) => {
            e.preventDefault();
            setSent(true);
          }}
        >
          {sent ? (
            <div className="success-state">
              <span>
                <Icon name="check" size={30} />
              </span>
              <h2>Claim submitted successfully</h2>
              <p>
                An administrator will review your proof. We'll notify you when the status changes.
              </p>
              <Button onClick={() => go("claims")}>View my claims</Button>
            </div>
          ) : (
            <>
              <h3>Your information</h3>
              <div className="form-grid">
                <Field label="Your Name" placeholder="Ananya Sharma" required />
                <Field label="Student ID" placeholder="CS2024038" required />
                <div className="full">
                  <Field label="Ownership Proof Description" required>
                    <textarea
                      rows={5}
                      placeholder="Describe when and where you last had the item, and details that verify ownership..."
                    />
                  </Field>
                </div>
                <div className="full">
                  <Field label="Additional Identifying Information">
                    <textarea
                      rows={4}
                      placeholder="Serial number, unique marks, contents, lock screen, or other private details..."
                    />
                  </Field>
                </div>
              </div>
              <div className="notice compact">
                <Icon name="lock" />
                <p>
                  Your proof is visible only to authorized administrators and is never shown
                  publicly.
                </p>
              </div>
              <div className="button-row">
                <Button kind="secondary" onClick={() => go("details")}>
                  Cancel
                </Button>
                <Button type="submit" icon="shield">
                  Submit claim
                </Button>
              </div>
            </>
          )}
        </form>
      </div>
    </div>
  );
}

function ReportTable({ compact = false, go }: { compact?: boolean; go: (p: Page) => void }) {
  const rows = items.slice(0, compact ? 4 : 6);
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {!compact && <th>Report ID</th>}
            <th>Item</th>
            <th>Type</th>
            <th>Date</th>
            <th>Location</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {rows.map((i) => (
            <tr key={i.id}>
              {!compact && <td className="mono">{i.id}</td>}
              <td>
                <div className="table-item">
                  <img src={i.image} />
                  <strong>{i.name}</strong>
                </div>
              </td>
              <td>
                <Badge>{i.type}</Badge>
              </td>
              <td>{i.date.replace(" 2025", "")}</td>
              <td>{i.location.split(" ·")[0]}</td>
              <td>
                <Badge
                  tone={
                    i.status === "Matched"
                      ? "approved"
                      : i.status === "Claim pending"
                        ? "pending"
                        : "neutral"
                  }
                >
                  {i.status}
                </Badge>
              </td>
              <td>
                <button className="row-action" onClick={() => go("details")}>
                  <Icon name="eye" />
                </button>
                {!compact && (
                  <button className="row-action">
                    <Icon name="more" />
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function MyReports({ go }: { go: (p: Page) => void }) {
  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <h2>My reports</h2>
          <p>Track and manage every item you've reported.</p>
        </div>
        <Button icon="plus" onClick={() => go("lost")}>
          New report
        </Button>
      </div>
      <DataToolbar placeholder="Search your reports..." />
      <section className="panel table-panel">
        <ReportTable go={go} />
        <Pagination />
      </section>
    </div>
  );
}

function MyClaims({ go }: { go: (p: Page) => void }) {
  const rows = [
    ["CL-2081", "Black Canvas Backpack", "18 Mar 2025", "Pending", "Verification in progress"],
    ["CL-2064", "Steel Water Bottle", "12 Mar 2025", "Approved", "Collect from Student Services"],
    ["CL-2039", "Wireless Earbuds", "03 Mar 2025", "Returned", "Collected on 06 Mar"],
    ["CL-2018", "Blue Notebook", "24 Feb 2025", "Rejected", "Proof did not match item"],
  ];
  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <h2>My claims</h2>
          <p>Track the review status of your ownership claims.</p>
        </div>
        <Button kind="outline" onClick={() => go("search")} icon="search">
          Find an item
        </Button>
      </div>
      <div className="stats-grid three">
        <Stat label="Claims submitted" value="6" icon="shield" tone="blue" />
        <Stat label="Under review" value="2" icon="clock" tone="amber" />
        <Stat label="Items returned" value="3" icon="check" tone="green" />
      </div>
      <section className="panel table-panel">
        <table>
          <thead>
            <tr>
              <th>Claim ID</th>
              <th>Item name</th>
              <th>Submission date</th>
              <th>Claim status</th>
              <th>Admin remarks</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r[0]}>
                <td className="mono">{r[0]}</td>
                <td>
                  <strong>{r[1]}</strong>
                </td>
                <td>{r[2]}</td>
                <td>
                  <Badge>{r[3]}</Badge>
                </td>
                <td>{r[4]}</td>
                <td>
                  <button className="text-btn">View details</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}

function DataToolbar({ placeholder }: { placeholder: string }) {
  return (
    <div className="data-toolbar">
      <div className="small-search">
        <Icon name="search" />
        <input placeholder={placeholder} />
      </div>
      <button>
        <Icon name="filter" /> All types <Icon name="chevron" />
      </button>
      <button>
        <Icon name="clock" /> Any status <Icon name="chevron" />
      </button>
    </div>
  );
}
function Pagination() {
  return (
    <div className="pagination">
      <p>
        Showing <strong>1–6</strong> of <strong>12</strong> results
      </p>
      <div>
        <button disabled>
          <Icon name="arrow" />
        </button>
        <button className="active">1</button>
        <button>2</button>
        <button>
          <Icon name="chevron" />
        </button>
      </div>
    </div>
  );
}

function AdminDashboard({ go }: { go: (p: Page) => void }) {
  return (
    <div className="page">
      <section className="welcome admin-welcome">
        <div>
          <span className="eyebrow">ADMIN OVERVIEW · LIVE</span>
          <h2>Good morning, Arjun</h2>
          <p>Here's what is happening across FindIt today.</p>
        </div>
        <Button kind="outline" icon="chart">
          Export report
        </Button>
      </section>
      <div className="stats-grid six">
        <Stat
          label="Total Students"
          value="4,286"
          icon="users"
          tone="blue"
          trend="+86 this month"
        />
        <Stat
          label="Total Reports"
          value="1,248"
          icon="file"
          tone="violet"
          trend="+12% this month"
        />
        <Stat label="Lost Items" value="186" icon="search" tone="red" />
        <Stat label="Found Items" value="243" icon="box" tone="blue" />
        <Stat label="Pending Claims" value="27" icon="clock" tone="amber" trend="7 need review" />
        <Stat
          label="Returned Items"
          value="819"
          icon="check"
          tone="green"
          trend="87.3% return rate"
        />
      </div>
      <div className="admin-chart-grid">
        <section className="panel chart-wide">
          <div className="section-head">
            <div>
              <h3>Monthly report activity</h3>
              <p>Lost and found reports over time</p>
            </div>
            <select>
              <option>Last 6 months</option>
            </select>
          </div>
          <LineChart />
        </section>
        <section className="panel donut-panel">
          <div className="section-head">
            <div>
              <h3>Report distribution</h3>
              <p>Current active reports</p>
            </div>
          </div>
          <div className="donut">
            <span>
              <strong>429</strong>
              <small>Total items</small>
            </span>
          </div>
          <div className="donut-legend">
            <p>
              <i className="blue" />
              Found items <strong>243</strong>
            </p>
            <p>
              <i className="navy" />
              Lost items <strong>186</strong>
            </p>
          </div>
        </section>
      </div>
      <div className="dashboard-grid admin-lower">
        <section className="panel">
          <div className="section-head">
            <div>
              <h3>Recent reports</h3>
              <p>Latest submissions across campus</p>
            </div>
            <button className="text-btn" onClick={() => go("manage-items")}>
              Manage all <Icon name="chevron" />
            </button>
          </div>
          <ReportTable compact go={go} />
        </section>
        <section className="panel pending-list">
          <div className="section-head">
            <div>
              <h3>Claims awaiting review</h3>
              <p>Prioritized by submission date</p>
            </div>
            <Badge tone="pending">7 pending</Badge>
          </div>
          {items.slice(0, 3).map((i, n) => (
            <div className="pending-item" key={i.id}>
              <div className="avatar sm">{["AS", "RK", "VM"][n]}</div>
              <div>
                <strong>{["Ananya Sharma", "Rohan Kumar", "Vikram Mehta"][n]}</strong>
                <small>Claimed {i.name}</small>
              </div>
              <span>{n + 1}h ago</span>
              <button onClick={() => go("manage-claims")}>
                <Icon name="chevron" />
              </button>
            </div>
          ))}
        </section>
      </div>
    </div>
  );
}

function LineChart() {
  return (
    <div className="line-chart">
      <div className="y-labels">
        <span>100</span>
        <span>75</span>
        <span>50</span>
        <span>25</span>
        <span>0</span>
      </div>
      <svg viewBox="0 0 700 190" preserveAspectRatio="none">
        <defs>
          <linearGradient id="area" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#2563eb" stopOpacity=".2" />
            <stop offset="100%" stopColor="#2563eb" stopOpacity="0" />
          </linearGradient>
        </defs>
        <path
          className="area"
          d="M0 150 C70 125 80 130 140 100 S230 120 280 75 S380 100 420 60 S510 80 560 42 S650 50 700 20 L700 190H0Z"
        />
        <path
          className="blue-line"
          d="M0 150 C70 125 80 130 140 100 S230 120 280 75 S380 100 420 60 S510 80 560 42 S650 50 700 20"
        />
        <path
          className="navy-line"
          d="M0 165 C60 140 90 150 140 125 S230 135 280 112 S370 125 420 90 S510 105 560 80 S650 90 700 65"
        />
      </svg>
      <div className="x-labels">
        {["Oct", "Nov", "Dec", "Jan", "Feb", "Mar"].map((m) => (
          <span key={m}>{m}</span>
        ))}
      </div>
    </div>
  );
}

function ManageItems({ go }: { go: (p: Page) => void }) {
  const [dialog, setDialog] = useState<string | null>(null);
  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <h2>Manage items</h2>
          <p>Review, moderate, and maintain all campus reports.</p>
        </div>
        <Button icon="plus">Add item</Button>
      </div>
      <DataToolbar placeholder="Search by item, ID, or student..." />
      <section className="panel table-panel">
        <table>
          <thead>
            <tr>
              <th>Item</th>
              <th>Student</th>
              <th>Category</th>
              <th>Type</th>
              <th>Location</th>
              <th>Date</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {items.map((i, n) => (
              <tr key={i.id}>
                <td>
                  <div className="table-item">
                    <img src={i.image} />
                    <div>
                      <strong>{i.name}</strong>
                      <small>{i.id}</small>
                    </div>
                  </div>
                </td>
                <td>{["Ananya S.", "Rohan K.", "Meera P.", "Dev A.", "Isha R.", "Kabir M."][n]}</td>
                <td>{i.category}</td>
                <td>
                  <Badge>{i.type}</Badge>
                </td>
                <td>{i.location.split(" ·")[0]}</td>
                <td>{i.date.replace(" 2025", "")}</td>
                <td>
                  <Badge tone={n < 2 ? "pending" : n === 2 ? "approved" : "neutral"}>
                    {n < 2 ? "Pending review" : n === 2 ? "Approved" : "Active"}
                  </Badge>
                </td>
                <td>
                  <div className="action-set">
                    <button onClick={() => go("details")} title="View">
                      <Icon name="eye" />
                    </button>
                    <button onClick={() => setDialog(`Approve ${i.name}?`)} title="Approve">
                      <Icon name="check" />
                    </button>
                    <button title="Edit">
                      <Icon name="edit" />
                    </button>
                    <button
                      className="danger"
                      onClick={() => setDialog(`Delete ${i.name}?`)}
                      title="Delete"
                    >
                      <Icon name="trash" />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination />
      </section>
      {dialog && (
        <Confirm
          title={dialog}
          text="This action will update the report and notify the student."
          onClose={() => setDialog(null)}
        />
      )}
    </div>
  );
}

function ManageClaims() {
  const [dialog, setDialog] = useState<string | null>(null);
  const rows = [
    ["CL-2087", "Black Canvas Backpack", "Ananya Sharma", "CS2024038"],
    ["CL-2085", "Wireless Headphones", "Rohan Kumar", "ME2023112"],
    ["CL-2082", "Steel Water Bottle", "Meera Patel", "EC2024041"],
    ["CL-2079", "Reading Glasses", "Dev Arora", "CE2022056"],
  ];
  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <h2>Manage claims</h2>
          <p>Verify ownership proof and resolve item claims.</p>
        </div>
        <Badge tone="pending">7 awaiting review</Badge>
      </div>
      <DataToolbar placeholder="Search claims, students, or items..." />
      <section className="panel table-panel">
        <table>
          <thead>
            <tr>
              <th>Claim ID</th>
              <th>Item</th>
              <th>Student</th>
              <th>Student ID</th>
              <th>Claim date</th>
              <th>Ownership proof</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r, n) => (
              <tr key={r[0]}>
                <td className="mono">{r[0]}</td>
                <td>
                  <strong>{r[1]}</strong>
                </td>
                <td>{r[2]}</td>
                <td>{r[3]}</td>
                <td>{`${18 - n} Mar 2025`}</td>
                <td>
                  <button className="text-btn">
                    <Icon name="file" /> Review proof
                  </button>
                </td>
                <td>
                  <Badge tone="pending">Pending</Badge>
                </td>
                <td>
                  <div className="action-set labeled">
                    <button onClick={() => setDialog(`Approve claim ${r[0]}?`)}>
                      <Icon name="check" />
                      Approve
                    </button>
                    <button className="danger" onClick={() => setDialog(`Reject claim ${r[0]}?`)}>
                      <Icon name="trash" />
                      Reject
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination />
      </section>
      {dialog && (
        <Confirm
          title={dialog}
          text="The claimant will be notified immediately. This decision will be recorded in the audit log."
          onClose={() => setDialog(null)}
        />
      )}
    </div>
  );
}

function Confirm({ title, text, onClose }: { title: string; text: string; onClose: () => void }) {
  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(e) => e.stopPropagation()}>
        <span className="modal-icon">
          <Icon name="alert" />
        </span>
        <h2>{title}</h2>
        <p>{text}</p>
        <div className="button-row">
          <Button kind="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={onClose}>Confirm action</Button>
        </div>
      </div>
    </div>
  );
}

function Students() {
  const rows = [
    ["CS2024038", "Ananya Sharma", "ananya@college.edu", "Computer Science", "6", "Active"],
    ["ME2023112", "Rohan Kumar", "rohan@college.edu", "Mechanical", "4", "Active"],
    ["EC2024041", "Meera Patel", "meera@college.edu", "Electronics", "6", "Active"],
    ["CE2022056", "Dev Arora", "dev@college.edu", "Civil", "8", "Inactive"],
    ["IT2023098", "Isha Reddy", "isha@college.edu", "Information Tech.", "4", "Active"],
  ];
  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <h2>Student management</h2>
          <p>Manage student accounts and campus access.</p>
        </div>
        <Button icon="plus">Add student</Button>
      </div>
      <DataToolbar placeholder="Search by name, ID, or email..." />
      <section className="panel table-panel">
        <table>
          <thead>
            <tr>
              <th>Student</th>
              <th>Student ID</th>
              <th>Email</th>
              <th>Department</th>
              <th>Semester</th>
              <th>Account status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r, n) => (
              <tr key={r[0]}>
                <td>
                  <div className="student-cell">
                    <div className="avatar sm">
                      {r[1]
                        .split(" ")
                        .map((x) => x[0])
                        .join("")}
                    </div>
                    <strong>{r[1]}</strong>
                  </div>
                </td>
                <td className="mono">{r[0]}</td>
                <td>{r[2]}</td>
                <td>{r[3]}</td>
                <td>Semester {r[4]}</td>
                <td>
                  <Badge tone={r[5] === "Active" ? "approved" : "rejected"}>{r[5]}</Badge>
                </td>
                <td>
                  <div className="action-set">
                    <button>
                      <Icon name="eye" />
                    </button>
                    <button>
                      <Icon name="edit" />
                    </button>
                    <label className="switch">
                      <input type="checkbox" defaultChecked={n !== 3} />
                      <i />
                    </label>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination />
      </section>
    </div>
  );
}

function Profile({ role }: { role: "student" | "admin" }) {
  const [saved, setSaved] = useState(false);
  return (
    <div className="page profile-page">
      <div className="page-heading">
        <div>
          <h2>Profile & settings</h2>
          <p>Manage your information, security, and preferences.</p>
        </div>
        {saved && <Badge tone="approved">Changes saved</Badge>}
      </div>
      <div className="settings-layout">
        <aside className="settings-nav">
          <button className="active">
            <Icon name="user" />
            Personal information
          </button>
          <button>
            <Icon name="lock" />
            Password & security
          </button>
          <button>
            <Icon name="bell" />
            Notifications
          </button>
          <button>
            <Icon name="settings" />
            Preferences
          </button>
        </aside>
        <section className="panel settings-panel">
          <div className="profile-header">
            <div className="profile-avatar">
              {role === "admin" ? "AR" : "AS"}
              <button>
                <Icon name="edit" size={13} />
              </button>
            </div>
            <div>
              <h2>{role === "admin" ? "Arjun Rao" : "Ananya Sharma"}</h2>
              <p>{role === "admin" ? "System Administrator" : "Computer Science · Semester 6"}</p>
              <button className="text-btn">Change photo</button>
            </div>
          </div>
          <hr />
          <form
            onSubmit={(e) => {
              e.preventDefault();
              setSaved(true);
            }}
          >
            <div className="form-grid">
              <Field
                label="Full Name"
                placeholder={role === "admin" ? "Arjun Rao" : "Ananya Sharma"}
              />
              <Field
                label={role === "admin" ? "Employee ID" : "Student ID"}
                placeholder={role === "admin" ? "ADM-004" : "CS2024038"}
              />
              <Field
                label="Email Address"
                type="email"
                placeholder={role === "admin" ? "arjun.rao@college.edu" : "ananya@college.edu"}
              />
              <Field label="Phone Number" placeholder="+91 98765 43210" />
              <Field label="Department">
                <Select>{role === "admin" ? "Student Services" : "Computer Science"}</Select>
              </Field>
              <Field label={role === "admin" ? "Role" : "Semester"}>
                <Select>{role === "admin" ? "Administrator" : "Semester 6"}</Select>
              </Field>
            </div>
            <div className="button-row end">
              <Button kind="secondary">Discard</Button>
              <Button type="submit">Save changes</Button>
            </div>
          </form>
          <hr />
          <div className="preference-row">
            <div>
              <strong>Email notifications</strong>
              <p>Receive updates when reports and claims change.</p>
            </div>
            <label className="switch">
              <input type="checkbox" defaultChecked />
              <i />
            </label>
          </div>
          <div className="preference-row">
            <div>
              <strong>Campus digest</strong>
              <p>Get a weekly summary of newly reported items.</p>
            </div>
            <label className="switch">
              <input type="checkbox" />
              <i />
            </label>
          </div>
        </section>
      </div>
    </div>
  );
}

export default function App() {
  const [page, setPage] = useState<Page>("login");
  const [selected, setSelected] = useState(items[0]);
  const [role, setRole] = useState<"student" | "admin">("student");
  const go = (p: Page) => {
    if (["admin", "manage-items", "manage-claims", "students"].includes(p)) {
      setRole("admin");
    } else if (["dashboard", "lost", "found", "search", "reports", "claims"].includes(p)) {
      setRole("student");
    }
    setPage(p);
    window.scrollTo(0, 0);
  };
  if (page === "login" || page === "register") return <Auth page={page} go={go} />;
  let screen: ReactNode;
  switch (page) {
    case "dashboard":
      screen = <Dashboard go={go} />;
      break;
    case "lost":
      screen = <ReportForm type="Lost" go={go} />;
      break;
    case "found":
      screen = <ReportForm type="Found" go={go} />;
      break;
    case "search":
      screen = <SearchPage go={go} select={setSelected} />;
      break;
    case "details":
      screen = <Details item={selected} go={go} />;
      break;
    case "claim":
      screen = <ClaimForm item={selected} go={go} />;
      break;
    case "reports":
      screen = <MyReports go={go} />;
      break;
    case "claims":
      screen = <MyClaims go={go} />;
      break;
    case "admin":
      screen = <AdminDashboard go={go} />;
      break;
    case "manage-items":
      screen = <ManageItems go={go} />;
      break;
    case "manage-claims":
      screen = <ManageClaims />;
      break;
    case "students":
      screen = <Students />;
      break;
    case "profile":
      screen = <Profile role={role} />;
      break;
  }
  return (
    <Shell page={page} go={go} role={role}>
      {screen}
    </Shell>
  );
}
