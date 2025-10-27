import matplotlib.pyplot as plt

# Data from JMH results
word_counts = [1000, 5000, 20000, 100000]
times_ms = [0.294, 1.186, 4.000, 21.678]

plt.figure(figsize=(8,5))
plt.plot(word_counts, times_ms, marker='o')
plt.xscale('log')
plt.yscale('log')
plt.xlabel('Input size (number of words)')
plt.ylabel('Average time per run (ms)')
plt.title('InvertedIndex.buildIndex performance')
plt.grid(True, which='both', ls='--', alpha=0.6)
for x,y in zip(word_counts, times_ms):
    plt.text(x, y*1.1, f"{y:.3f} ms", ha='center')

plt.tight_layout()
plt.savefig('app/build/reports/inverted_index_benchmark.png')
print('Saved plot to app/build/reports/inverted_index_benchmark.png')
