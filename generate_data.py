import random 
print("Generating 100,000 relationships...") 
with open('data/pokec-100k.txt', 'w') as f: 
    for i in range(100000): 
        source = random.randint(1, 50000) 
        target = random.randint(1, 50000) 
        while source == target: 
            target = random.randint(1, 50000) 
        f.write(f"{source} {target}\n") 
        if i %% 10000 == 0: 
            print(f"Generated {i} relationships") 
print("? Dataset created: data/pokec-100k.txt") 
