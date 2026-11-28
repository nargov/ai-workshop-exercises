# Module 4: Wiki Pulse

A brief from the product owner, the data format in `data/event-format.md`, and a two-minute
recording of the feed in `data/sample-events.jsonl`. Your instructor will tell you what to do with it.

---

## Product brief: Wiki Pulse

Wikimedia publishes a live feed of every edit made on Wikipedia and its sister sites. It is
always on, and it is busy: dozens of events every second.

```bash
curl -N -H 'User-Agent: workshop-exercise' https://stream.wikimedia.org/v2/stream/recentchange
```

The team that maintains a Wikipedia language edition wants a small dashboard that shows what is
happening right now. They also want it to tell them when something looks unusual.

### What they asked for

- How busy things are right now.
- Which wikis and which pages are getting the most edits at the moment.
- How much of the activity comes from bots.
- The biggest change made recently.
- An alert when a user is editing far more than normal, which could be vandalism or a script out of control.
- An alert when a page is suddenly getting edits from several people, which could be an edit war or breaking news.
- A regular short text summary, for people who don't want to keep the page open.
- A web page that updates live.

They would also like to replay a recording of the feed instead of the live one. That is for demos,
and for checking that the dashboard works.

### Not in the first version

- Saving anything to a database
- Logins, or more than one person using it at once
- Anything that isn't about edits, such as page views

### Success

A maintainer opens the page, sees a live view of the edits, and is told when a user or a page is
behaving unusually.
